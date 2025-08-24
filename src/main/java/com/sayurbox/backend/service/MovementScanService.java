package com.sayurbox.backend.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.*;
import com.sayurbox.backend.persistence.projection.LocationScan;
import com.sayurbox.backend.persistence.projection.LocationSkuSummariesScan;
import com.sayurbox.backend.persistence.projection.StagingLocation;
import com.sayurbox.backend.request.ScanItem;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.response.PaginationResponse;
import com.sayurbox.backend.response.SkuByIdResponse;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import org.apache.commons.collections.map.HashedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.sayurbox.backend.util.Constants.*;


@Service
public class MovementScanService extends BaseService{

    @Autowired
    private StorageShelfService storageShelfService;

    @Autowired
    private StoragePalletService storagePalletService;

    @Autowired
    private StorageContainerService storageContainerService;

    @Autowired
    OssService ossService;

    @Autowired
    private InvLocationTaggingDao invLocationTaggingDao;

    @Autowired
    private InvStagingJobLocationDao invStagingJobLocationDao;

    @Autowired
    private InvStagingLocationDao invStagingLocationDao;

    @Autowired
    private InvWarehouseAreaDao invWarehouseAreaDao;

    @Autowired
    private InvInventorySummariesDao invInventorySummariesDao;

    @Autowired
    private InvInventoryHistoryDao invInventoryHistoryDao;

    @Autowired
    private InvLocationTaggingHistoryDao invLocationTaggingHistoryDao;

    @Autowired
    private InvStockBalanceDao invStockBalanceDao;

    @Autowired
    private InvTargetMovementScanDao invTargetMovementScanDao;

    @Autowired
    private InvInTransitStorageDao invInTransitStorageDao;


    public DataResponse scanItemByCode(String code, String warehouseUuid, Long targetMovementId, String scanFor) {

        DataResponse response = new DataResponse();
        if(Utilities.isBlank(code) || Utilities.isBlank(warehouseUuid)){
            response.setIsSuccess(false);
            response.setData(null);
            response.setMessage("item code and warehouse_uuid should not be empty");
            return response;
        }


        InvTargetMovementScan targetMovement = null;
        if(Utilities.isNotBlank(targetMovementId)){
            targetMovement = invTargetMovementScanDao.getById(targetMovementId);
        }
        if(Utilities.isBlank(scanFor)) {
            scanFor = "source";
        }

        BlockingQueue<Map<Long, StorageSearch>> searchStorageQueue = new LinkedBlockingQueue<>(3);

        var producerContainer = new QueueProducer(STORAGE_TYPE_CONTAINER, code, searchStorageQueue, warehouseUuid);
        var producerPallet = new QueueProducer(STORAGE_TYPE_PALLET, code, searchStorageQueue, warehouseUuid);
        var producerShelf = new QueueProducer(STORAGE_TYPE_SHELF, code, searchStorageQueue, warehouseUuid);

        new Thread(producerContainer).start();
        new Thread(producerPallet).start();
        new Thread(producerShelf).start();

        StorageSearch storageSearch = null;
        int counter = 0;

        while(true) {
            try {
                var itemMap = searchStorageQueue.take();
                if(Utilities.isNotBlank(itemMap)) {
                    Map.Entry<Long,StorageSearch> entry = itemMap.entrySet().iterator().next();
                    var key = entry.getKey();
                    if(key > 0) {
                        storageSearch = entry.getValue();
                        break;
                    }
                }
                counter++;
            } catch (InterruptedException exception){
                System.out.println("Consume failed");
                break;

            } catch (Exception e) {
                break;
            }
            if(counter >= 3) {
                break;
            }
        }
        if (Utilities.isBlank(storageSearch)){
            response.setIsSuccess(false);
            response.setData(null);
            response.setMessage("Item with code " + code + " is not found");
            return response;
        }

        if(storageSearch.itemType.equals(LOCATION_PALLET_ITEM_TYPE)) {
            var palletScanDto = this.scanPalletByCode(storageSearch.pallet, warehouseUuid);
            if (Utilities.isNotBlank(palletScanDto)) {
                Long areaItem = null;
                Long areaTargetMovement = null;
                if(Utilities.isNotBlank(targetMovement)) {
                    var pallet = palletScanDto.getPallet();
                    var shelf = palletScanDto.getShelf();
                    var containerList = palletScanDto.getContainerList();

                    if(Utilities.isNotBlank(shelf)) {
                        areaItem = shelf.getAreaId();
                    } else if(Utilities.isNotBlank(pallet)) {
                        areaItem = pallet.getAreaId();
                    }

                    if(scanFor.equals("destination")) {
                        areaTargetMovement = targetMovement.getAreaDestination();
                    } else if(scanFor.equals("source")) {
                        areaTargetMovement = targetMovement.getAreaSource();
                    }

                    if(Utilities.isNotBlank(areaItem) && Utilities.isNotBlank(areaTargetMovement)) {
                        if(areaItem != areaTargetMovement) {
                            response.setIsSuccess(false);
                            response.setData(null);
                            response.setMessage("Area of pallet " + code + " is not match with area " +
                                    scanFor + " of target movement");
                            return response;
                        }
                    }
                    var skuTarget = targetMovement.getSkuUuid();
                    if(Utilities.isNotBlank(containerList)) {
                        if(scanFor.equals("source")) {
                            boolean findedTargetSku = false;
                            for(var container:containerList) {
                                if(Utilities.isNotBlank(container.getSkuList())) {
                                    var sku = container.getSkuList().get(0);
                                    if(sku.getSkuUuid().equals(skuTarget)) {
                                        findedTargetSku = true;
                                        break;
                                    }
                                }
                            }
                            if(Boolean.FALSE.equals(findedTargetSku)) {
                                response.setIsSuccess(false);
                                response.setData(null);
                                response.setMessage("Containers in pallet " + code +
                                        " Does not contain SKU that match with Target Movement");
                                return response;
                            }
                        }
                    }
                }
                response.setData(palletScanDto);
            }
        }

        if(storageSearch.itemType.equals(LOCATION_CONTAINER_ITEM_TYPE)) {
            var containerScanDto = this.scanContainerByCode(storageSearch.container);
            if(Utilities.isNotBlank(containerScanDto)){
                if(Utilities.isNotBlank(targetMovement) && containerScanDto.getContainerList().size() > 0) {
                    var container = containerScanDto.getContainerList().get(0);
                    var containerAreaId = container.getAreaId();
                    if(containerAreaId != targetMovement.getAreaSource()) {
                        response.setIsSuccess(false);
                        response.setData(null);
                        response.setMessage("Area of container "+ code + " is not match with area source of target movement");
                        return response;
                    }
                    if(Utilities.isNotBlank(container.getSkuList())) {
                        var sku = container.getSkuList().get(0);
                        if(!sku.getSkuUuid().equals(targetMovement.getSkuUuid())) {
                            response.setIsSuccess(false);
                            response.setData(null);
                            response.setMessage("Container "+ code +" does not contain Target Movement SKU ("+ sku.getSkuDescription()+")");
                            return response;
                        }
                    }
                }
                response.setData(containerScanDto);
            }
        }

        if(storageSearch.itemType.equals(LOCATION_SHELF_ITEM_TYPE)) {
            var shelfScanDto = this.scanShelfByCode(storageSearch.shelf);
            if (Utilities.isNotBlank(shelfScanDto)) {
                if(Utilities.isNotBlank(targetMovement)){
                    var shelfAreaId = shelfScanDto.getShelf().getAreaId();
                    if(scanFor.equals("source")) {
                        var targetMovementAreaSource = targetMovement.getAreaSource();
                        if(shelfAreaId != targetMovementAreaSource) {
                            response.setIsSuccess(false);
                            response.setData(null);
                            response.setMessage("Area of shelf "+ code +" is not match with area source of target movement");
                            return response;
                        }
                    }
                    if(scanFor.equals("destination")) {
                        var targetMovementAreaDestination = targetMovement.getAreaDestination();
                        if(shelfAreaId != targetMovementAreaDestination) {
                            response.setIsSuccess(false);
                            response.setData(null);
                            response.setMessage("Area of shelf "+ code + " is not match with area destination of target movement");
                            return response;
                        }
                    }
                }
                response.setData(shelfScanDto);
            }
        }
        response.setIsSuccess(true);
        response.setMessage("successfully get data");
        return response;
    }

    @Transactional
    public DataResponse saveMovementScan(MovementScanDto payload, String email) {

        var locationStagingJob = this.mappingLocationStagingJobFromPayload(payload, email);
        if(Utilities.isBlank(locationStagingJob)) {
            return null;
        }
        var savedStagingJobLocation = invStagingJobLocationDao.saveStagingJobLocation(locationStagingJob);

        if(Utilities.isBlank(savedStagingJobLocation)) {
            return null;
        }
        if (Utilities.isBlank(payload.getSourceScanItem())){
            return null;
        }
        var invStagingLocationList = this.mapStagingLocationFromPayload(payload,
                savedStagingJobLocation.getId(), email);

        var deletedStaging = invStagingLocationDao.deleteByJobId(savedStagingJobLocation.getId());
        if(Utilities.isBlank(deletedStaging)) {
            return null;
        }
        var savedStagingList = invStagingLocationDao.saveAll(invStagingLocationList);

        if(Utilities.isBlank(savedStagingList)) {
            return null;
        }

        var movementScanDto = new MovementScanDto();
        movementScanDto.setJobId(savedStagingJobLocation.getId());
        movementScanDto.setWarehouseUuid(savedStagingJobLocation.getWarehouseUuid());
        movementScanDto.setCodeTransaction(savedStagingJobLocation.getCodeTransaction());
        movementScanDto.setTransactionStatus(savedStagingJobLocation.getTransactionStatus());
        movementScanDto.setTransactionNumber(savedStagingJobLocation.getTransactionNumber());
        movementScanDto.setSourceScanItem(payload.getSourceScanItem());
        movementScanDto.setDestinationScanItem(payload.getDestinationScanItem());

        var response = new DataResponse();
        response.setIsSuccess(true);
        response.setData(movementScanDto);
        response.setIsSubmitted(true);
        return response ;
    }


    @Transactional
    public DataResponse submitMovementScan(MovementScanDto payload, String email) {
        DataResponse response = null;
        List<Long> containerSourceIdList = new ArrayList<>();
        Long palletSourceId = null;
        Long shelfSourceId = null;
        Long areaSourceId = null;

        Map<Long, Double> mapDecreaseQtyContainer = new HashMap<>();
        Map<Long, Double> mapChangesQtyInvSummariesSource = new HashMap<>();
        Map<Long, Long> mapContainerInvSummariesSource = new HashMap<>();
        Map<Long, LocationSkuSummariesScanDto> skuSummaries = new HashMap<>();
        Map<Long, Boolean> movedContainerMap = new HashedMap();

        List<Long> usedContainerList = new ArrayList<>();
        List<Long> usedPalletList = new ArrayList<>();
        List<Long> usedShelfList = new ArrayList<>();

        List<Long> freePalletList = new ArrayList<>();
        List<Long> freeContainerList = new ArrayList<>();
        List<Long> freeShelfList = new ArrayList<>();


        if(Utilities.isNotBlank(payload.getSourceScanItem())){
            var palletSource = payload.getSourceScanItem().getPallet();
            if(Utilities.isNotBlank(palletSource)){
                palletSourceId = palletSource.getId();
            }
            var shelfSource = payload.getSourceScanItem().getShelf();
            if(Utilities.isNotBlank(shelfSource)){
                shelfSourceId = shelfSource.getId();
                areaSourceId = shelfSource.getAreaId();
            }
        }

        var shelfDestination = payload.getDestinationScanItem().getShelf();
        var palletDestination = payload.getDestinationScanItem().getPallet();
        Long palletDestinationId = null;
        Long shelfDestinationId = null;
        if(Utilities.isNotBlank(palletDestination)) {
            palletDestinationId = Utilities.isNotBlank(palletDestination.getId()) ? palletDestination.getId() : null;
        }
        if(Utilities.isNotBlank(shelfDestination)) {
            shelfDestinationId =  Utilities.isNotBlank(shelfDestination.getId()) ? shelfDestination.getId() : null;
        }


        usedPalletList.add(palletDestinationId);
        usedShelfList.add(shelfDestinationId);

        var containerDestList = payload.getDestinationScanItem().getContainerList();

        Long destinationAreaId;

        if(Utilities.isNotBlank(shelfDestination.getAreaId())) {
            destinationAreaId = shelfDestination.getAreaId();
        } else if (Utilities.isNotBlank(palletDestination.getAreaId())){
            destinationAreaId = palletDestination.getAreaId();
        } else {
            destinationAreaId = null;
        }

        List<InvInventorySummaries> updatedInvSummariesList = new ArrayList<>();
        List<InvLocationTagging> newLocationTaggingList = new ArrayList<>();

        if(Utilities.isBlank(containerDestList)
                && Utilities.isNotBlank(shelfDestinationId)
                && palletDestinationId.equals(palletSourceId)) { // if moving empty pallet

            List<InvLocationTagging> locationTaggingList = new ArrayList<>();
            InvLocationTagging palletLocations = new InvLocationTagging();
            if(Utilities.isNotBlank(shelfSourceId)) {
                var existLocationTaggingOfPalletAndShelf = invLocationTaggingDao.findByPalletAndShelf(palletDestinationId, shelfSourceId);
                if(Utilities.isNotBlank(existLocationTaggingOfPalletAndShelf)) {
                    palletLocations = existLocationTaggingOfPalletAndShelf.get(0);
                }
            }
            palletLocations.setPallet(palletDestinationId);
            palletLocations.setShelf(shelfDestinationId);
            palletLocations.setAreaId(destinationAreaId);
            palletLocations.setIsActive(true);
            palletLocations.setUpdatedBy(email);
            palletLocations.setCreatedBy(email);

            freePalletList.add(palletSourceId);
            locationTaggingList.add(palletLocations);
            invLocationTaggingDao.saveAll(locationTaggingList);

            var stagingJobLocation = this.mappingLocationStagingJobFromPayload(payload, email);
            stagingJobLocation.setTransactionStatus("completed");

            var savedStagingJobLocation = invStagingJobLocationDao.saveStagingJobLocation(stagingJobLocation);
            List<InvStagingLocation> stagingLocationList = this.mapStagingLocationFromPayload(payload,
                    savedStagingJobLocation.getId(), email);

            for(var stagingLocation: stagingLocationList) {
                stagingLocation.setIsCompleted(true);
                stagingLocation.setAreaShelfDestination(destinationAreaId);
                stagingLocation.setAreaPalletDestination(destinationAreaId);
                stagingLocation.setAreaDestination(destinationAreaId);
            }

            invStagingLocationDao.saveAll(stagingLocationList);

            var locationTaggingHistory = new InvLocationTaggingHistory();

            locationTaggingHistory.setWarehouseUuid(payload.getWarehouseUuid());
            locationTaggingHistory.setStagingJobLocationId(savedStagingJobLocation.getId());
            locationTaggingHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_MOVEMENT);
            locationTaggingHistory.setIsActive(true);
            locationTaggingHistory.setUpdatedBy(email);
            locationTaggingHistory.setCreatedBy(email);

            invLocationTaggingHistoryDao.save(locationTaggingHistory);

            List<Long> updatedPalletList = Stream.concat(usedPalletList.stream(),
                    freePalletList.stream()).collect(Collectors.toList());

            List<Long> updatedContainerList = Stream.concat(usedContainerList.stream(),
                    freeContainerList.stream()).collect(Collectors.toList());

            List<Long> updatedShelfList = Stream.concat(usedShelfList.stream(),
                    freeShelfList.stream()).collect(Collectors.toList());;

            storageShelfService.updateShelfUsageStatus(usedShelfList, STORAGE_USAGE_STATUS_USED);
            storagePalletService.updatePalletUsageStatus(freePalletList, STORAGE_USAGE_STATUS_FREE);

            var updatedStorageDto = new UpdatedStorageDto();
            updatedStorageDto.setPalleIdList(updatedPalletList);
            updatedStorageDto.setContainerIdList(updatedContainerList);
            updatedStorageDto.setShelfIdList(updatedShelfList);

            response = new DataResponse();
            response.setData(updatedStorageDto);
            response.setIsSuccess(true);
            response.setIsSubmitted(true);

            return response;
        }
        List<Long> emptyContainerIdList = new ArrayList<>();
        Map<Long, Boolean> existedContainerLocationTaggingMap = new HashMap<>();
        if(Utilities.isNotBlank(containerDestList)) { // if moving many containers
            for(var containerDest : containerDestList) {
                movedContainerMap.put(containerDest.getId(), true);
                if(Utilities.isNotBlank(containerDest.getSkuList())){
                    var sku = containerDest.getSkuList().get(0);
                    var isGetFromOtherContainer = !sku.getFromContainerId().equals(containerDest.getId());
                    if(Utilities.isNotBlank(sku.getFromContainerId()) && isGetFromOtherContainer) { // if a container get sku from other container
                        var newLocationTagging = new InvLocationTagging();
                        newLocationTagging.setShelf(shelfDestinationId);
                        newLocationTagging.setPallet(palletDestinationId);
                        newLocationTagging.setContainer(containerDest.getId());
                        newLocationTagging.setQty(sku.getInitialWeight());
                        newLocationTagging.setUom(sku.getUom());
                        newLocationTagging.setAreaId(destinationAreaId);
                        newLocationTagging.setIsActive(true);
                        var fromContainerId = sku.getFromContainerId();
                        var decreaseQtyValueContainer = sku.getInitialWeight();

                        mapDecreaseQtyContainer.put(fromContainerId, decreaseQtyValueContainer);
                        newLocationTaggingList.add(newLocationTagging);
                        containerSourceIdList.add(sku.getFromContainerId());
                    } else {
                        containerSourceIdList.add(containerDest.getId());
                    }
                    var summariesId = sku.getSummariesId();
                    var newDecreaseQtyInvSummaries =  mapChangesQtyInvSummariesSource.getOrDefault(sku.getSummariesId(), 0.0) + sku.getInitialWeight();
                    mapChangesQtyInvSummariesSource.put(summariesId, newDecreaseQtyInvSummaries);
                    mapContainerInvSummariesSource.put(containerDest.getId(), sku.getSummariesId());
                    skuSummaries.put(sku.getSummariesId(), sku);
                    usedContainerList.add(containerDest.getId());
                } else {
                    emptyContainerIdList.add(containerDest.getId());
                    containerSourceIdList.add(containerDest.getId());
                }
            }
            var existedLocationTaggingList = invLocationTaggingDao.getInvLocationTaggingByContainerIn(containerSourceIdList);

            for(var locationTagging: existedLocationTaggingList) {
                if(mapDecreaseQtyContainer.containsKey(locationTagging.getContainer())){
                    var decreaseQtyContainer = mapDecreaseQtyContainer.getOrDefault(locationTagging.getContainer(), 0.0);
                    var afterQty = locationTagging.getQty() - decreaseQtyContainer;
                    locationTagging.setQty(afterQty);
                    if(afterQty <= 0) {
                        freeContainerList.add(locationTagging.getContainer());
                        locationTagging.setQty(null);
                        locationTagging.setSummaries(null);
                        locationTagging.setUom(null);
                    }
                }
                if(movedContainerMap.containsKey(locationTagging.getContainer())) {
                    locationTagging.setShelf(shelfDestinationId);
                    locationTagging.setPallet(palletDestinationId);
                    locationTagging.setAreaId(destinationAreaId);
                }
                existedContainerLocationTaggingMap.put(locationTagging.getContainer(), true);
            }

            if(Utilities.isNotBlank(emptyContainerIdList)) {
                for(var containerId: emptyContainerIdList) {
                    if(existedContainerLocationTaggingMap.containsKey(containerId)) {
                        freeContainerList.add(containerId);
                        continue;
                    }
                    var newLocationTagging = new InvLocationTagging();
                    newLocationTagging.setShelf(shelfDestinationId);
                    newLocationTagging.setAreaId(destinationAreaId);
                    newLocationTagging.setPallet(palletDestinationId);
                    newLocationTagging.setContainer(containerId);
                    newLocationTagging.setCreatedBy(email);
                    newLocationTagging.setUpdatedBy(email);
                    newLocationTagging.setIsActive(true);
                    freeContainerList.add(containerId);
                    newLocationTaggingList.add(newLocationTagging);
                }
            }

            var combinedLocationTaggingList = Stream.concat(newLocationTaggingList.stream(),
                    existedLocationTaggingList.stream()).collect(Collectors.toList());

            var areaList = invWarehouseAreaDao.
                    findAreaByWarehouseUuid(payload.getWarehouseUuid());
            Map<Long, InvWarehouseArea> areaMap = areaList.stream().
                    collect(Collectors.toMap(InvWarehouseArea::getId, Function.identity()));

            Map<String, InvStockBalance> mappingStockBalance = new HashMap<>();

            List<InvInventoryHistory> historyList = new ArrayList<>();
            for(var sku : skuSummaries.values()) {
                var newStockBalance = new InvStockBalance();
                var sourceInvSummaries = invInventorySummariesDao.get(sku.getSummariesId());
                var previousSourceQty = sourceInvSummaries.getQty();
                var decreaseValue = mapChangesQtyInvSummariesSource.getOrDefault(
                        sourceInvSummaries.getId(), 0.0);
                var afterSourceQty = previousSourceQty - decreaseValue;
                sourceInvSummaries.setQty(afterSourceQty);

                var destinationInvSummaries = invInventorySummariesDao.get(
                        sourceInvSummaries.getWmsPoSkuCode(),
                        payload.getWarehouseUuid(),
                        areaMap.get(destinationAreaId),
                        sku.getSkuUuid(),
                        sourceInvSummaries.getCodeGrade(),
                        sourceInvSummaries.getExpiryDate()
                );
                Double previousDestinationInvSummariesQty = 0.0;
                Double afterDestinationInvSummariesQty;

                if(Utilities.isBlank(destinationInvSummaries)) {
                    afterDestinationInvSummariesQty = mapChangesQtyInvSummariesSource.getOrDefault(sourceInvSummaries.getId(), 0.0);
                    destinationInvSummaries = new InvInventorySummaries();
                    destinationInvSummaries.setWarehouse(sourceInvSummaries.getWarehouse());
                    destinationInvSummaries.setWmsPoSkuCode(sourceInvSummaries.getWmsPoSkuCode());
                    destinationInvSummaries.setCodeGrade(sourceInvSummaries.getCodeGrade());
                    destinationInvSummaries.setExpiryDate(Utilities.isNotBlank(sourceInvSummaries.getExpiryDate())? sourceInvSummaries.getExpiryDate():null);
                    destinationInvSummaries.setArea(areaMap.get(destinationAreaId));
                    destinationInvSummaries.setSkuUuid(sourceInvSummaries.getSkuUuid());
                    destinationInvSummaries.setQty(afterDestinationInvSummariesQty);
                    destinationInvSummaries.setInboundDate(sourceInvSummaries.getInboundDate());
                    destinationInvSummaries.setIsActive(true);
                    destinationInvSummaries.setSupplierName(sourceInvSummaries.getSupplierName());
                    destinationInvSummaries.setSupplierUuid(sourceInvSummaries.getSupplierUuid());
                    destinationInvSummaries.setUom(sourceInvSummaries.getUom());
                    destinationInvSummaries.setPhotos(sourceInvSummaries.getPhotos());
                    destinationInvSummaries.setUploadPhotos(sourceInvSummaries.getUploadPhotos());
                    destinationInvSummaries.setCreatedAt(Utilities.getCurrentDateTime());
                    destinationInvSummaries.setCreatedBy(email);
                } else {
                    previousDestinationInvSummariesQty = destinationInvSummaries.getQty();
                    afterDestinationInvSummariesQty = previousDestinationInvSummariesQty + mapChangesQtyInvSummariesSource.
                            getOrDefault(sourceInvSummaries.getId(), 0.0);
                    destinationInvSummaries.setQty(afterDestinationInvSummariesQty);

                }

                destinationInvSummaries.setMoveFromSummariesId(sourceInvSummaries.getId());
                var itemInvHistory = new InvInventoryHistory();
                itemInvHistory.setAreaDestination(destinationAreaId);
                itemInvHistory.setAreaSource(sourceInvSummaries.getArea().getId());
                itemInvHistory.setCodeGrade(destinationInvSummaries.getCodeGrade());
                itemInvHistory.setCodeTransaction(Constants.CODE_TRANSACTION_STOCK_MOVEMENT);
                itemInvHistory.setExpiryDate(destinationInvSummaries.getExpiryDate());
                itemInvHistory.setInboundDate(destinationInvSummaries.getInboundDate());
                itemInvHistory.setQty(decreaseValue);
                itemInvHistory.setSkuUuid(destinationInvSummaries.getSkuUuid());
                itemInvHistory.setSupplierName(destinationInvSummaries.getSupplierName());
                itemInvHistory.setSupplierUuid(destinationInvSummaries.getSupplierUuid());
                itemInvHistory.setUom(destinationInvSummaries.getUom());
                itemInvHistory.setWarehouseDestination(destinationInvSummaries.getWarehouse());
                itemInvHistory.setWarehouseSource(sourceInvSummaries.getWarehouse());
                itemInvHistory.setWmsPoSkuCode(destinationInvSummaries.getWmsPoSkuCode());
                itemInvHistory.setUpdatedBy(email);
                itemInvHistory.setCreatedBy(email);
                itemInvHistory.setRipenessLevel(0);

                if(Utilities.isNotBlank(destinationInvSummaries.getUploadPhotos()))
                    itemInvHistory.setUploadPhotos(destinationInvSummaries.getUploadPhotos());
                else
                    itemInvHistory.setPhotos(destinationInvSummaries.getPhotos());
                itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());

                var stockBalanceUniqueCode = UUID.randomUUID().toString();
                itemInvHistory.setKeyStockBalanceTemp(stockBalanceUniqueCode);
                historyList.add(itemInvHistory);

                if(sourceInvSummaries.getId().equals(destinationInvSummaries.getId())){
                    sourceInvSummaries.setStockBalanceTempKey(stockBalanceUniqueCode+"#"+"SAME");
                    destinationInvSummaries.setStockBalanceTempKey(stockBalanceUniqueCode+"#"+"SAME");
                } else {
                    sourceInvSummaries.setStockBalanceTempKey(stockBalanceUniqueCode+"#"+"SOURCE");
                    destinationInvSummaries.setStockBalanceTempKey(stockBalanceUniqueCode+"#"+"DESTINATION");
                }

                sourceInvSummaries.setUpdatedBy(email);
                destinationInvSummaries.setUpdatedBy(email);

                updatedInvSummariesList.add(sourceInvSummaries);
                updatedInvSummariesList.add(destinationInvSummaries);

                newStockBalance.setFromToQty(decreaseValue);
                newStockBalance.setPreviousQtyAreaSource(previousSourceQty);
                newStockBalance.setAfterQtyAreaSource(afterSourceQty);
                newStockBalance.setCodeTransaction(CODE_TRANSACTION_STOCK_MOVEMENT);
                newStockBalance.setPreviousQtyAreaDestination(previousDestinationInvSummariesQty);
                newStockBalance.setAfterQtyAreaDestination(afterDestinationInvSummariesQty);
                newStockBalance.setCreatedBy(email);
                newStockBalance.setUpdatedBy(email);
                mappingStockBalance.put(stockBalanceUniqueCode, newStockBalance);
            }

            var savedSummariesList = invInventorySummariesDao.saveAll(updatedInvSummariesList);

            Map<Long, Long> mapSourceAndDestinationSummariesId = new HashMap<>();
            for(var invSummaries : savedSummariesList) {
                String keyStockBalanceSummaries = invSummaries.getStockBalanceTempKey();
                var keySplit = keyStockBalanceSummaries.split("#");
                var stockBalance = mappingStockBalance.get(keySplit[0]);
                if(keySplit[1].equals("DESTINATION")) {
                    if(Utilities.isNotBlank(stockBalance)) {
                        stockBalance.setSummariesDestination(invSummaries);
                    }
                } else if (keySplit[1].equals("SOURCE")){
                    if(Utilities.isNotBlank(stockBalance)) {
                        stockBalance.setSummariesSource(invSummaries);
                    }
                } else if (keySplit[1].equals("SAME")) {
                    if(Utilities.isNotBlank(stockBalance)) {
                        stockBalance.setSummariesSource(invSummaries);
                        stockBalance.setSummariesDestination(invSummaries);
                        stockBalance.setPreviousQtyAreaSource(invSummaries.getQty());
                        stockBalance.setPreviousQtyAreaDestination(invSummaries.getQty());
                        stockBalance.setAfterQtyAreaSource(invSummaries.getQty());
                        stockBalance.setAfterQtyAreaDestination(invSummaries.getQty());
                        stockBalance.setFromToQty(0.0);
                    }
                }
                mappingStockBalance.put(keySplit[0], stockBalance);

                if(Utilities.isBlank(invSummaries.getMoveFromSummariesId())) {
                    continue;
                }

                mapSourceAndDestinationSummariesId.put(invSummaries.getMoveFromSummariesId(), invSummaries.getId());
            }

            for (var locationTagging: combinedLocationTaggingList) {
                var containerId = locationTagging.getContainer();
                var previousSummariesId = mapContainerInvSummariesSource.get(containerId);

                if(Utilities.isNotBlank(previousSummariesId)){
                    var afterSummariesId = Long.valueOf(0L);
                    afterSummariesId = mapSourceAndDestinationSummariesId.get(previousSummariesId);
                    locationTagging.setSummaries(afterSummariesId);
                }

                locationTagging.setUpdatedBy(email);
                if(Utilities.isBlank(locationTagging.getCreatedBy())) {
                    locationTagging.setCreatedBy(email);
                }
            }

            var savedHistoryList = invInventoryHistoryDao.saveAll(historyList);

            for(var history: savedHistoryList) {
                var keyStockBalance = history.getKeyStockBalanceTemp();

                var stockBalance = mappingStockBalance.get(keyStockBalance);
                stockBalance.setHistory(history);
                mappingStockBalance.put(keyStockBalance, stockBalance);
            }

            invStockBalanceDao.saveAll(mappingStockBalance.values().stream().collect(Collectors.toList()));

            invLocationTaggingDao.saveAll(combinedLocationTaggingList);

            var stagingJobLocation = this.mappingLocationStagingJobFromPayload(payload, email);
            stagingJobLocation.setTransactionStatus("completed");

            var savedStagingJobLocation = invStagingJobLocationDao.saveStagingJobLocation(stagingJobLocation);
            List<InvStagingLocation> stagingLocationList = this.mapStagingLocationFromPayload(payload,
                    savedStagingJobLocation.getId(), email);

            for(var stagingLocation: stagingLocationList) {
                var afterSummariesId = Long.valueOf(0L);
                afterSummariesId = mapSourceAndDestinationSummariesId.get(stagingLocation.getSummariesSource());
                stagingLocation.setSummariesDestination(afterSummariesId);
                stagingLocation.setIsCompleted(true);
                stagingLocation.setAreaShelfDestination(destinationAreaId);
                stagingLocation.setAreaPalletDestination(destinationAreaId);
                if(Utilities.isNotBlank(stagingLocation.getFreeContainerDestination())) {
                    stagingLocation.setAreaFreeContainerDestination(destinationAreaId);
                } else {
                    stagingLocation.setAreaContainerDestination(destinationAreaId);
                }
                stagingLocation.setAreaDestination(destinationAreaId);
            }

            var deletedStaging = invStagingLocationDao.deleteByJobId(savedStagingJobLocation.getId());
            if(Utilities.isBlank(deletedStaging)) {
                return null;
            }
            invStagingLocationDao.saveAll(stagingLocationList);

            var locationTaggingHistory = new InvLocationTaggingHistory();

            locationTaggingHistory.setWarehouseUuid(payload.getWarehouseUuid());
            locationTaggingHistory.setStagingJobLocationId(savedStagingJobLocation.getId());
            locationTaggingHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_MOVEMENT);
            locationTaggingHistory.setIsActive(true);
            locationTaggingHistory.setUpdatedBy(email);
            locationTaggingHistory.setCreatedBy(email);

            invLocationTaggingHistoryDao.save(locationTaggingHistory);
            if(Utilities.isNotBlank(palletSourceId)){
                if(!palletSourceId.equals(palletDestinationId)) {
                    var locationsTaggingFromSourcePallet = invLocationTaggingDao.findByPalletAndIsActiveTrue(palletSourceId);
                    if(Utilities.isBlank(locationsTaggingFromSourcePallet) && Utilities.isNotBlank(shelfSourceId)) {
                        freePalletList.add(palletSourceId);
                        InvLocationTagging palletLocations = new InvLocationTagging();
                        if(Utilities.isNotBlank(shelfSourceId)) {
                            var existLocationTaggingOfPalletAndShelf = invLocationTaggingDao.findByPalletAndShelf(palletDestinationId, shelfSourceId);
                            if(Utilities.isNotBlank(existLocationTaggingOfPalletAndShelf)) {
                                palletLocations = existLocationTaggingOfPalletAndShelf.get(0);
                            }
                        }
                        palletLocations.setPallet(palletSourceId);
                        palletLocations.setShelf(shelfSourceId);
                        palletLocations.setAreaId(areaSourceId);
                        palletLocations.setIsActive(true);

                        palletLocations.setUpdatedBy(email);
                        palletLocations.setCreatedBy(email);

                        List<InvLocationTagging> locationTaggingList = new ArrayList<>();

                        locationTaggingList.add(palletLocations);
                        invLocationTaggingDao.saveAll(locationTaggingList);
                    }
                }
            }

            if(Utilities.isNotBlank(shelfSourceId)){
                var locationTaggingFromSourceShelf = invLocationTaggingDao.findByShelfAndIsActiveTrue(shelfSourceId);
                if(Utilities.isBlank(locationTaggingFromSourceShelf)){
                    freeShelfList.add(shelfSourceId);
                }
            }

            storageContainerService.updateContainerUsageStatus(usedContainerList, STORAGE_USAGE_STATUS_USED);
            storagePalletService.updatePalletUsageStatus(usedPalletList, STORAGE_USAGE_STATUS_USED);
            storageShelfService.updateShelfUsageStatus(usedShelfList, STORAGE_USAGE_STATUS_USED);

            if(Utilities.isNotBlank(freePalletList)) {
                storagePalletService.updatePalletUsageStatus(freePalletList, STORAGE_USAGE_STATUS_FREE);
            }

            if(Utilities.isNotBlank(freeContainerList)) {
                storageContainerService.updateContainerUsageStatus(freeContainerList, STORAGE_USAGE_STATUS_FREE);
            }

            if(Utilities.isNotBlank(freeShelfList)) {
                storageShelfService.updateShelfUsageStatus(freeShelfList, STORAGE_USAGE_STATUS_FREE);
            }

            List<Long> updatedPalletList = Stream.concat(usedPalletList.stream(),
                    freePalletList.stream()).collect(Collectors.toList());
            List<Long> updatedContainerList = Stream.concat(usedContainerList.stream(),
                    freeContainerList.stream()).collect(Collectors.toList());

            List<Long> updatedShelfList = Stream.concat(usedShelfList.stream(),
                    freeShelfList.stream()).collect(Collectors.toList());;


            var updatedStorageDto = new UpdatedStorageDto();
            updatedStorageDto.setPalleIdList(updatedPalletList);
            updatedStorageDto.setContainerIdList(updatedContainerList);
            updatedStorageDto.setShelfIdList(updatedShelfList);

            response = new DataResponse();
            response.setData(updatedStorageDto);
            response.setIsSuccess(true);
            response.setIsSubmitted(true);
        }
        return response;
    }

    public void updateStorageStatus(String warehouseUuid, UpdatedStorageDto updatedStorageDto) {
        var palletIdList = updatedStorageDto.getPalleIdList();
        var shelfIdList = updatedStorageDto.getShelfIdList();
        var containerIdList = updatedStorageDto.getContainerIdList();

        if(Utilities.isNotBlank(palletIdList)) {
            var palletList = storagePalletService.getPalletByIdList(warehouseUuid, palletIdList);
            if(Utilities.isNotBlank(palletList)){
                storagePalletService.updatePalletToCache(palletList);
            }
        }

        if(Utilities.isNotBlank(shelfIdList)) {
            var shelfList = storageShelfService.getShelfByIdList(warehouseUuid, shelfIdList);
            if(Utilities.isNotBlank(shelfList)) {
                storageShelfService.updateShelfToCache(shelfList);
            }
        }
        if(Utilities.isNotBlank(containerIdList)) {
            var containerList = storageContainerService.getContainerByIdListAndWarehouse(warehouseUuid, containerIdList);
            if(Utilities.isNotBlank(containerList)) {
                storageContainerService.updateContainerToCache(containerList);
            }
        }

    }

    public List<String> getListSkuUuids(MovementScanDto payload) {
        List<String> skuUuidList = new ArrayList<>();

        if(Utilities.isNotBlank(payload.getDestinationScanItem())){
            var containerDest = payload.getDestinationScanItem().getContainerList();
            if(Utilities.isBlank(containerDest)) {
                return skuUuidList;
            }
            for(var container: containerDest) {
                var skuList = container.getSkuList();
                if(Utilities.isNotBlank(skuList) && skuList.size() > 0) {
                    skuUuidList.add(skuList.get(0).getSkuUuid());
                }
            }
        }
        return skuUuidList;
    }

    public Object getDetailPausedMovement(Long jobId) {
        var response = new MovementScanDto();

        var pausedMovementStagingJob = invStagingJobLocationDao.findById(jobId);
        if (Utilities.isBlank(pausedMovementStagingJob)) {
            return null;
        }

        response.setJobId(pausedMovementStagingJob.getId());
        response.setCodeTransaction(pausedMovementStagingJob.getCodeTransaction());
        response.setTransactionNumber(pausedMovementStagingJob.getTransactionNumber());
        response.setWarehouseUuid(pausedMovementStagingJob.getWarehouseUuid());
        response.setTransactionStatus(pausedMovementStagingJob.getTransactionStatus());

        var areaList = invWarehouseAreaDao.
                findAreaByWarehouseUuid(pausedMovementStagingJob.getWarehouseUuid());

        var areaNameMap = areaList.stream().
                collect(Collectors.toMap(InvWarehouseArea::getId, InvWarehouseArea::getAreaName));

        var stagingLocationSourceList = invStagingLocationDao.getSourceStagingLocationByJobId(jobId);
        var stagingLocationDestinationList = invStagingLocationDao.getDestinationStagingLocationByJobId(jobId);


        var source = new ScanItem();
        var destination = new ScanItem();

        LocationScanDto palletSource = null;
        LocationScanDto palletDestination = null;

        LocationScanDto shelfSource = null;
        LocationScanDto shelfDestination = null;

        var containerSourceList = this.getContainerListPausedMovementDetail(stagingLocationSourceList, areaNameMap);
        var containerDestinationList = this.getContainerListPausedMovementDetail(stagingLocationDestinationList, areaNameMap);


        if(Utilities.isNotBlank(stagingLocationSourceList.get(0))) {
            if(Utilities.isNotBlank(stagingLocationSourceList.get(0).getShelfId())) {
                var stagingLocationSource = stagingLocationSourceList.get(0);
                shelfSource = this.getShelfPausedMovementDetail(stagingLocationSource, areaNameMap);

            }

            if(Utilities.isNotBlank(stagingLocationSourceList.get(0).getPalletId())) {
                var stagingLocationSource = stagingLocationSourceList.get(0);
                palletSource = this.getPalletPausedMovementDetail(stagingLocationSource, areaNameMap);

            }
        }

        if(Utilities.isNotBlank(stagingLocationDestinationList.get(0))) {
            if(Utilities.isNotBlank(stagingLocationDestinationList.get(0).getPalletId())) {
                var stagingLocationDestination = stagingLocationDestinationList.get(0);
                palletDestination = this.getPalletPausedMovementDetail(stagingLocationDestination, areaNameMap);
            }


            if(Utilities.isNotBlank(stagingLocationDestinationList.get(0).getShelfId())) {
                var stagingLocationDestination = stagingLocationDestinationList.get(0);
                shelfDestination = this.getShelfPausedMovementDetail(stagingLocationDestination, areaNameMap);
            }
        }

        source.setShelf(shelfSource);
        source.setPallet(palletSource);
        source.setContainerList(containerSourceList);

        destination.setShelf(shelfDestination);
        destination.setPallet(palletDestination);
        destination.setContainerList(containerDestinationList);

        response.setSourceScanItem(source);
        response.setDestinationScanItem(destination);

        return response;
    }

    @Transactional
    public GenericResponse discardPausedMovement(Long jobId){

        if (Utilities.isBlank(jobId))
            return null;

        GenericResponse response;
        try {
            invStagingLocationDao.softDeleteStagingLocationByJobId(jobId);
            invStagingJobLocationDao.softDeleteById(jobId);
            response = new GenericResponse();
            response.setIsSuccess(true);
            response.setMessage("Successfully Delete");
        } catch (Exception e) {
            throw e;
        }

        return response;
    }

    public PaginationResponse getHistoryMovement(String warehouseUuid, int page){
        if (Utilities.isBlank(warehouseUuid))
            return null;
        if (page < 1) {
            page = 1;
        }
        Pageable pagination = PageRequest.of(page-1, ASSETS_ROWS_PER_PAGE, Sort.by("updatedAt").descending());

        var movementHistoryList = invLocationTaggingHistoryDao.findMovementScanHistorySummaries(
                warehouseUuid, CODE_TRANSACTION_STOCK_MOVEMENT, pagination);

        List<MovementScanHistoryDto> movementScanHistoryDtoList = new ArrayList<>();
        var areaList = invWarehouseAreaDao.
                findAreaByWarehouseUuid(warehouseUuid);

        var areaNameMap = areaList.stream().
                collect(Collectors.toMap(InvWarehouseArea::getId, InvWarehouseArea::getAreaName));

        ObjectMapper mapper = new ObjectMapper();

        for(var movementHistory: movementHistoryList) {
            var movementHistoryDto = new MovementScanHistoryDto();
            movementHistoryDto.setMovementNumber(movementHistory.getTransactionNumber());
            movementHistoryDto.setMovedContainer(movementHistory.getTotalContainer());
            movementHistoryDto.setMovedPallet(movementHistory.getTotalPallet());
            movementHistoryDto.setPerson(movementHistory.getUpdatedBy());
            movementHistoryDto.setMovedAt(movementHistory.getUpdatedAt().getTime());

            List<String> areaSourceList = new ArrayList<>();
            List<String> areaDestinationList = new ArrayList<>();
            try {
                areaSourceList = mapper.readValue(movementHistory.getAreaSource(), new TypeReference<List<String>>(){});
                areaDestinationList = mapper.readValue(movementHistory.getAreaDestination(), new TypeReference<List<String>>(){});
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }

            String areaSource = this.getAreaNames(areaSourceList,null, areaNameMap);
            String areaDestination = this.getAreaNames(areaDestinationList, null, areaNameMap);

            movementHistoryDto.setAreaSource(areaSource);
            movementHistoryDto.setAreaDestination(areaDestination);
            movementScanHistoryDtoList.add(movementHistoryDto);
        }
        Long totalHistory = invLocationTaggingHistoryDao.countByWarehouseUuidAndCodeTransaction(warehouseUuid,
                CODE_TRANSACTION_STOCK_MOVEMENT);
        var response = new PaginationResponse();
        response.setData(movementScanHistoryDtoList);
        response.setIsSuccess(true);
        response.setTotalEntries(totalHistory);
        return response;
    }

    public PaginationResponse getPausedMovement(String warehouseUuid, int page){
        var response = new PaginationResponse();

        if (Utilities.isBlank(warehouseUuid))
            return null;
        if (page < 1) {
            page = 1;
        }
        Pageable pagination = PageRequest.of(page-1, ASSETS_ROWS_PER_PAGE, Sort.by("updatedAt").descending());
        var pausedMovementList = invStagingJobLocationDao.
                findByWarehouseUuidAndTransactionStatusAndCodeTransactionAndIsActiveTrue(
                        warehouseUuid, Constants.MOVEMENT_SCAN_STATUS_BREAK,
                        CODE_TRANSACTION_STOCK_MOVEMENT, pagination);


        var areaList = invWarehouseAreaDao.
                findAreaByWarehouseUuid(warehouseUuid);

        var areaNameMap = areaList.stream().
                collect(Collectors.toMap(InvWarehouseArea::getId, InvWarehouseArea::getAreaName));

        var pausedMovementScanDtoList = new ArrayList<PausedMovementScanSummariesDto>();
        for (InvStagingJobLocation pausedMovement : pausedMovementList){
            var pausedMovementScanDto = new PausedMovementScanSummariesDto();

            pausedMovementScanDto.setJobId(pausedMovement.getId());
            pausedMovementScanDto.setMovementNumber(pausedMovement.getTransactionNumber());
            pausedMovementScanDto.setTotalContainer(pausedMovement.getTotalContainer());
            pausedMovementScanDto.setPausedAt(pausedMovement.getPausedAt().getTime());
            pausedMovementScanDto.setLastMember(pausedMovement.getUpdatedBy());

            var areaMovement = pausedMovement.getArea();
            var areaSourceList = (List<Integer>) areaMovement.get("source");
            var areaDestinationList = (List<Integer>) areaMovement.get("destination");

            String areaSource = this.getAreaNames(null, areaSourceList, areaNameMap);
            String areaDestination = this.getAreaNames(null, areaDestinationList, areaNameMap);

            pausedMovementScanDto.setAreaSource(areaSource);
            pausedMovementScanDto.setAreaDestination(areaDestination);

            pausedMovementScanDtoList.add(pausedMovementScanDto);
        }

        var countPausedMovement =  this.countPausedMovement(warehouseUuid);

        response.setIsSuccess(true);
        response.setMessage("Successfully get Data");
        response.setTotalEntries(countPausedMovement.getPausedMovementCount());
        response.setData(pausedMovementScanDtoList);
        return response;
    }

    public MovementScanDashboardDto countPausedMovement(String warehouseUuid) {
        if (Utilities.isBlank(warehouseUuid))
            return null;

        Long countPausedMovement = invStagingJobLocationDao.countByWarehouseUuidAndCodeTransaction(
                warehouseUuid,
                CODE_TRANSACTION_STOCK_MOVEMENT,
                Constants.MOVEMENT_SCAN_STATUS_BREAK
        );
        var movementScanDashboardDto = new MovementScanDashboardDto();
        movementScanDashboardDto.setPausedMovementCount(countPausedMovement);
        return movementScanDashboardDto;
    }

    public PaginationResponse getTargetMovementScanSummaries(String warehouseUuid, int page) {
        var response = new PaginationResponse();

        if (Utilities.isBlank(warehouseUuid))
            return null;
        if (page < 1) {
            page = 1;
        }
        Pageable pagination = PageRequest.of(page-1, ASSETS_ROWS_PER_PAGE, Sort.by("updatedAt").descending());
        var targetDate = this.determineTargetMovement();
        var targetMovementList = invTargetMovementScanDao.findByWarehouseUuidAndTargetDateAndIsActiveTrue(warehouseUuid, targetDate, pagination);

        if(Utilities.isBlank(targetMovementList)) {
            response.setIsSuccess(true);
            response.setTotalEntries(0L);
            response.setMessage("No data found");
            response.setData(new ArrayList<>());
            return response;
        }

        var warehouseAreaList = invWarehouseAreaDao.findAreaByWarehouseUuid(warehouseUuid);
        List<String> skuNumberList = new ArrayList<>();
        for(var targetMovement: targetMovementList) {
            skuNumberList.add(targetMovement.getSkuNumber());
        }
        var skuDataList = ossService.getSkuByListSkuNumber(skuNumberList);

        var mapSkuName = skuDataList.stream().collect
                (Collectors.toMap(SkuSummariesDto::getSkuNumber, SkuSummariesDto::getSkuDescription));
        var areaNameMap =  warehouseAreaList.stream().collect(Collectors.toMap(InvWarehouseArea::getId, InvWarehouseArea::getAreaName));
        List<TargetMovementScanSummariesDto> targetMovementSummariesList = new ArrayList<>();
        for(var targetMovement: targetMovementList) {
            var targetMovementSummaries = new TargetMovementScanSummariesDto();

            var targetRemaining = targetMovement.getTotalMove() - targetMovement.getTargetUos().doubleValue();
            if(targetRemaining > 0) {
                targetRemaining = 0;
            }
            var moved = (targetMovement.getTotalMove()/targetMovement.getTargetUos().doubleValue())*100;
            String status = "";
            if(targetMovement.getTotalMove() == 0) {
                status = "Open";
            } else {
                status = targetRemaining >= 0 ? "Completed": "In Progress";
            }
            targetMovementSummaries.setId(targetMovement.getId());
            targetMovementSummaries.setGrade(targetMovement.getSkuName());
            if(mapSkuName.containsKey(targetMovement.getSkuNumber())) {
                var skuName = mapSkuName.get(targetMovement.getSkuNumber());
                targetMovementSummaries.setGrade(skuName);
            }
            targetMovementSummaries.setSkuNumber(targetMovement.getSkuNumber());
            targetMovementSummaries.setSkuCategory(targetMovement.getCategoryName());
            targetMovementSummaries.setTotalMovement(targetMovement.getTotalMove());
            targetMovementSummaries.setTargetMovement(targetMovement.getTargetUos().doubleValue());
            targetMovementSummaries.setTargetRemaining(targetRemaining);
            targetMovementSummaries.setMoved(moved);
            targetMovementSummaries.setAreaSource(areaNameMap.get(targetMovement.getAreaSource()));
            targetMovementSummaries.setAreaDestination(areaNameMap.get(targetMovement.getAreaDestination()));
            targetMovementSummaries.setStatus(status);
            targetMovementSummariesList.add(targetMovementSummaries);

        }

        response.setData(targetMovementSummariesList);
        response.setIsSuccess(true);
        response.setMessage("Successfully get data");
        var totalEntries = this.getTotalEntriesTargetMovementScan(warehouseUuid);
        if(Utilities.isNotBlank(totalEntries)) {
            response.setTotalEntries(totalEntries);
        }
        return response;

    }

    public void updateTargetMovement(MovementScanDto payload, String email) {

        var warehouse = payload.getWarehouseUuid();
        if(Utilities.isBlank(warehouse)) {
            return;
        }

        var destinationScanItem = payload.getDestinationScanItem();
        if(Utilities.isBlank(destinationScanItem)) {
            return;
        }

        var shelfDestination = destinationScanItem.getShelf();
        if(Utilities.isBlank(shelfDestination)) {
            return;
        }

        var areaDestinationId = shelfDestination.getAreaId();

        var movementTargetDate = this.determineTargetMovement();

        var mapExistTargetMovementScan = this.getTargetMovementScanMap(warehouse, movementTargetDate);

        if(Utilities.isBlank(mapExistTargetMovementScan)) {
            return;
        }

        Map<String, InvTargetMovementScan> mapUpdatedTargetMovementScan = new HashMap<>();
        var sourceScanItem = payload.getSourceScanItem();

        if(Utilities.isBlank(sourceScanItem)) {
            return;
        }
        var containerList = sourceScanItem.getContainerList();
        if(Utilities.isBlank(containerList)) {
            return;
        }
        for(var container: containerList) {
            var skuList = container.getSkuList();
            if(Utilities.isNotBlank(skuList)) {
                var sku = skuList.get(0);
                if(Utilities.isNotBlank(sku)) {
                    var areaSourceId = sku.getAreaId();

                    var mapKey = warehouse + "#" + sku.getSkuUuid() + "#" + movementTargetDate + "#" + areaSourceId + "#" + areaDestinationId;
                    var existTargetMovementScan = mapExistTargetMovementScan.get(mapKey);

                    if(Utilities.isBlank(existTargetMovementScan)){
                        continue;
                    }

                    var updatedTargetMovementScan = mapUpdatedTargetMovementScan.get(mapKey);
                    if(Utilities.isNotBlank(updatedTargetMovementScan)) {
                        var moveQty = sku.getInitialWeight();
                        updatedTargetMovementScan.setUpdatedBy(email);
                        updatedTargetMovementScan.setUpdatedAt(Utilities.getCurrentDateTime());
                        updatedTargetMovementScan.setTotalMove(updatedTargetMovementScan.getTotalMove() + moveQty);
                    } else {
                        var moveQty = sku.getInitialWeight();
                        existTargetMovementScan.setTotalMove(existTargetMovementScan.getTotalMove() + moveQty);
                        existTargetMovementScan.setUpdatedAt(Utilities.getCurrentDateTime());
                        existTargetMovementScan.setUpdatedBy(email);
                        mapUpdatedTargetMovementScan.put(mapKey, existTargetMovementScan);
                    }

                }
            }


        }
        invTargetMovementScanDao.saveAll(new ArrayList<>(mapUpdatedTargetMovementScan.values()));
    }

    public Map<String, InvTargetMovementScan> getTargetMovementScanMap(String warehouseUuid, Date targetDate) {
        var targetMovementList = invTargetMovementScanDao.findAllByWarehouseAndTargetDateAndIsActiveTrue(warehouseUuid, targetDate);

        if(Utilities.isBlank(targetMovementList)) {
            return null;
        }

        Map<String, InvTargetMovementScan> targetMovementMap = new HashMap<>();


        for(var targetMovement:targetMovementList){
            var skuUuid = targetMovement.getSkuUuid();
            var areaSourceId = targetMovement.getAreaSource();
            var areaDestinationId = targetMovement.getAreaDestination();
            var mapKey = warehouseUuid + "#" + skuUuid + "#" + targetDate + "#" + areaSourceId + "#" + areaDestinationId;
            targetMovementMap.put(mapKey,targetMovement);
        }

        return targetMovementMap;

    }

    public MovementScanDashboardDto countTargetMovement(String warehouseUuid) {
        var countTargetMovement = this.getTotalEntriesTargetMovementScan(warehouseUuid);
        if(Utilities.isBlank(countTargetMovement)) {
            return null;
        }

        var movementScanDashboardDto = new MovementScanDashboardDto();
        movementScanDashboardDto.setTargetMovementCount(countTargetMovement);
        return movementScanDashboardDto;
    }

    public MovementScanDashboardDto percentageTargetMovement(String warehouseUuid) {
        if(Utilities.isBlank(warehouseUuid)){
            return null;
        }
        var targetDate = determineTargetMovement();
        var targetMovementList = invTargetMovementScanDao.findAllByWarehouseAndTargetDateAndIsActiveTrue(warehouseUuid, targetDate);
        var sum = 0D;
        var counter = 0D;
        for(var targetMovement: targetMovementList) {
            var movedPercentage = (targetMovement.getTotalMove()/targetMovement.getTargetUos().doubleValue())*100;
            sum += movedPercentage;
            counter++;
        }
        var totalPercentage = sum/counter;
        var movementScanDashboardDto = new MovementScanDashboardDto();
        movementScanDashboardDto.setTargetMovementPercentage(totalPercentage);
        return movementScanDashboardDto;
    }

    public MovementScanDashboardDto countOutstanding(String warehouseUuid) {
        if(Utilities.isBlank(warehouseUuid)){
            return null;
        }
        var targetDate = determineTargetMovement();
        var targetMovementList = invTargetMovementScanDao.findAllByWarehouseAndTargetDateAndIsActiveTrue(warehouseUuid, targetDate);
        var counterOutstanding = 0L;
        for(var targetMovement: targetMovementList) {
            if(targetMovement.getTotalMove() > 0) {
                continue;
            }
            counterOutstanding++;
        }
        var movementScanDashboardDto = new MovementScanDashboardDto();
        movementScanDashboardDto.setOutstandingCount(counterOutstanding);
        return movementScanDashboardDto;
    }

    public Long getTotalEntriesTargetMovementScan(String warehouseUuid) {
        if(Utilities.isBlank(warehouseUuid)){
            return null;
        }
        var targetDate = determineTargetMovement();
        return invTargetMovementScanDao.getTotalEntriesTargetMovementScan(warehouseUuid, targetDate);
    }

    public Object saveTargetMovementScan(List<TargetMovementScanDto> targetMovementScanList, String email) {

        Map<String, InvTargetMovementScan> targetMovementScanMap = new HashMap<>();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        for(var targetMovement: targetMovementScanList) {
            var checkTargetMovement = invTargetMovementScanDao.get(
                    targetMovement.getWarehouse(), targetMovement.getSkuUuid(),
                    targetMovement.getTargetDate(), targetMovement.getAreaSource(), targetMovement.getAreaDestination());

            String targetMovementKey = targetMovement.getWarehouse()+"#"+targetMovement.getSkuUuid()+"#"+
                    dateFormat.format(targetMovement.getTargetDate())+"#"+
                    targetMovement.getAreaSource()+"#"+targetMovement.getAreaDestination();

            if(Utilities.isBlank(checkTargetMovement)) {
                var existed = targetMovementScanMap.get(targetMovementKey);
                if(Utilities.isNotBlank(existed)){
                    targetMovementScanMap.get(targetMovementKey).
                            setTargetUos(targetMovementScanMap.get(targetMovementKey).getTargetUos() + targetMovement.getTargetUos());
                } else {
                    var targetMovementScan = new InvTargetMovementScan();
                    targetMovementScan.setTargetDate(targetMovement.getTargetDate());
                    targetMovementScan.setWarehouse(targetMovement.getWarehouse());
                    targetMovementScan.setSkuUuid(targetMovement.getSkuUuid());
                    targetMovementScan.setSkuName(targetMovement.getSkuName());
                    targetMovementScan.setSkuNumber(targetMovement.getSkuNumber());
                    targetMovementScan.setTargetUos(targetMovement.getTargetUos());
                    targetMovementScan.setTotalMove(0D);
                    targetMovementScan.setCreatedAt(Utilities.getCurrentDateTime());
                    targetMovementScan.setCreatedBy(email);
                    targetMovementScan.setAreaSource(targetMovement.getAreaSource());
                    targetMovementScan.setAreaDestination(targetMovement.getAreaDestination());
                    targetMovementScan.setCategoryId(targetMovement.getCategoryId());
                    targetMovementScan.setCategoryName(targetMovement.getCategoryName());
                    targetMovementScan.setUpdatedBy(email);
                    targetMovementScan.setIsActive(true);
                    targetMovementScanMap.put(targetMovementKey, targetMovementScan);

                }
            } else {
                checkTargetMovement.setUpdatedAt(Utilities.getCurrentDateTime());
                checkTargetMovement.setUpdatedBy(email);
                if (targetMovementScanMap.get(targetMovementKey) != null) {
                    targetMovementScanMap.get(targetMovementKey).setTargetUos(targetMovementScanMap.get(targetMovementKey).getTargetUos() + targetMovement.getTargetUos());
                } else {
                    checkTargetMovement.setTargetUos(targetMovement.getTargetUos());
                    targetMovementScanMap.put(targetMovementKey, checkTargetMovement);
                }
            }
        }
        var saveResult = invTargetMovementScanDao.saveAll(new ArrayList<>(targetMovementScanMap.values()));
        return saveResult;
    }

    public DataResponse updateInTransitStorage(MovementScanDto payload, String email, String transactionType) {
        var stagingJobLocationId = payload.getJobId();

        var inTransitStorageList = invInTransitStorageDao.findByStagingJobLocationId(stagingJobLocationId);

        if(transactionType.equals("discard") && Utilities.isNotBlank(inTransitStorageList)) {
            List<Long> usedPalletIdList = new ArrayList<>();
            List<Long> freePalletIdList = new ArrayList<>();

            List<Long> usedContainerIdList = new ArrayList<>();
            List<Long> freeContainerIdList = new ArrayList<>();

            for(var inTransitStorage: inTransitStorageList) {
                if(inTransitStorage.getStorageType().equals(LOCATION_CONTAINER_ITEM_TYPE)){
                    if(inTransitStorage.getPreviousUsageStatus().equals(STORAGE_USAGE_STATUS_FREE)){
                        freeContainerIdList.add(inTransitStorage.getStorageId());
                    } else if (inTransitStorage.getPreviousUsageStatus().equals(STORAGE_USAGE_STATUS_USED)) {
                        usedContainerIdList.add(inTransitStorage.getStorageId());
                    }
                } else if (inTransitStorage.getStorageType().equals(LOCATION_PALLET_ITEM_TYPE)){
                    if(inTransitStorage.getPreviousUsageStatus().equals(STORAGE_USAGE_STATUS_FREE)){
                        freePalletIdList.add(inTransitStorage.getStorageId());
                    } else if (inTransitStorage.getPreviousUsageStatus().equals(STORAGE_USAGE_STATUS_USED)) {
                        usedPalletIdList.add(inTransitStorage.getStorageId());
                    }
                }
                inTransitStorage.setIsActive(false);
            }
            if(Utilities.isNotBlank(inTransitStorageList)) {
                invInTransitStorageDao.saveAll(inTransitStorageList);
            }

            var response = this.updateUsageStatusStorage(freeContainerIdList, usedContainerIdList,null,
                    freePalletIdList, usedPalletIdList, null);
            return response;
        }

        if(transactionType.equals("submit") && Utilities.isBlank(inTransitStorageList)) { // if directly submit without save movement
            return null;
        }

        if(transactionType.equals("save") && Utilities.isBlank(inTransitStorageList)){ // if first time save movement
            List<Long> inTransitPalletIdList = new ArrayList<>();
            List<Long> inTransitContainerIdList = new ArrayList<>();
            inTransitStorageList = new ArrayList<>();
            var sourcePallet = payload.getSourceScanItem().getPallet();
            if(Utilities.isNotBlank(sourcePallet)) {
                var storagePalletInTransit = new InvInTransitStorage();
                storagePalletInTransit.setStorageId(sourcePallet.getId());
                storagePalletInTransit.setStorageType(sourcePallet.getItemType());
                storagePalletInTransit.setStorageCode(sourcePallet.getCode());
                storagePalletInTransit.setPreviousUsageStatus(sourcePallet.getUsageStatus());
                storagePalletInTransit.setStagingJobLocationId(stagingJobLocationId);
                storagePalletInTransit.setCreatedBy(email);
                storagePalletInTransit.setUpdatedBy(email);
                storagePalletInTransit.setIsActive(true);
                inTransitStorageList.add(storagePalletInTransit);
                inTransitPalletIdList.add(sourcePallet.getId());
            }

            var sourceContainerList = payload.getSourceScanItem().getContainerList();
            if(Utilities.isNotBlank(sourceContainerList)) {
                for(var container: sourceContainerList) {
                    var storageContainerInTransit = new InvInTransitStorage();
                    storageContainerInTransit.setStorageId(container.getId());
                    storageContainerInTransit.setStorageType(container.getItemType());
                    storageContainerInTransit.setStorageCode(container.getCode());
                    storageContainerInTransit.setPreviousUsageStatus(container.getUsageStatus());
                    storageContainerInTransit.setStagingJobLocationId(stagingJobLocationId);
                    storageContainerInTransit.setCreatedBy(email);
                    storageContainerInTransit.setUpdatedBy(email);
                    storageContainerInTransit.setIsActive(true);
                    inTransitStorageList.add(storageContainerInTransit);
                    inTransitContainerIdList.add(container.getId());
                }
            }
            if(Utilities.isNotBlank(inTransitStorageList)) {
                invInTransitStorageDao.saveAll(inTransitStorageList);
            }
            if(Utilities.isNotBlank(inTransitPalletIdList)){
                storagePalletService.updatePalletUsageStatus(inTransitPalletIdList, STORAGE_USAGE_STATUS_IN_TRANSIT);
            }
            if(Utilities.isNotBlank(inTransitContainerIdList)) {
                storageContainerService.updateContainerUsageStatus(inTransitContainerIdList, STORAGE_USAGE_STATUS_IN_TRANSIT);
            }
            var updatedStorageDto = new UpdatedStorageDto();
            updatedStorageDto.setPalleIdList(inTransitPalletIdList);
            updatedStorageDto.setContainerIdList(inTransitContainerIdList);
            updatedStorageDto.setShelfIdList(new ArrayList<>());

            var response = new DataResponse();
            response.setData(updatedStorageDto);
            response.setIsSuccess(true);
            response.setIsSubmitted(true);
            return response;
        }

        Map<String, InvInTransitStorage> mapInTransitStorageFromDatabase = new HashMap<>();
        Map<String, LocationScanDto> mapStorageFromPayload = new HashMap<>();
        List<String> codeFromPayloadList = new ArrayList<>();
        List<String> codeFromDatabaseList = new ArrayList<>();
        var palletSource = payload.getSourceScanItem().getPallet();
        if(Utilities.isNotBlank(palletSource)) {
            mapStorageFromPayload.put(palletSource.getCode(), palletSource);
            codeFromPayloadList.add(palletSource.getCode());
        }
        var containerSourceList = payload.getSourceScanItem().getContainerList();
        if(Utilities.isNotBlank(containerSourceList)) {
            for(var container: containerSourceList) {
                mapStorageFromPayload.put(container.getCode(), container);
                codeFromPayloadList.add(container.getCode());
            }
        }

        for(var inTransitStorage: inTransitStorageList) {
            mapInTransitStorageFromDatabase.put(inTransitStorage.getStorageCode(), inTransitStorage);
            codeFromDatabaseList.add(inTransitStorage.getStorageCode());
        }

        List<Long> usedPalletIdList = new ArrayList<>();
        List<Long> freePalletIdList = new ArrayList<>();

        List<Long> usedContainerIdList = new ArrayList<>();
        List<Long> freeContainerIdList = new ArrayList<>();

        for(var itemCode: codeFromDatabaseList) {
            if(mapStorageFromPayload.containsKey(itemCode)) { // if data in database also appears in payload
                continue;
            }
            var storageFromDb = mapInTransitStorageFromDatabase.get(itemCode);
            if(storageFromDb.getStorageType().equals(LOCATION_CONTAINER_ITEM_TYPE)){
              if(storageFromDb.getPreviousUsageStatus().equals(STORAGE_USAGE_STATUS_FREE)){
                  freeContainerIdList.add(storageFromDb.getStorageId());
              } else if (storageFromDb.getPreviousUsageStatus().equals(STORAGE_USAGE_STATUS_USED)) {
                  usedContainerIdList.add(storageFromDb.getStorageId());
              }
            } else if (storageFromDb.getStorageType().equals(LOCATION_PALLET_ITEM_TYPE)){
                if(storageFromDb.getPreviousUsageStatus().equals(STORAGE_USAGE_STATUS_FREE)){
                    freePalletIdList.add(storageFromDb.getStorageId());
                } else if (storageFromDb.getPreviousUsageStatus().equals(STORAGE_USAGE_STATUS_USED)) {
                    usedPalletIdList.add(storageFromDb.getStorageId());
                }
            }
            mapInTransitStorageFromDatabase.get(itemCode).setIsActive(false);
        }

        List<Long> inTransitPalletIdList = new ArrayList<>();
        List<Long> inTransitContainerIdList = new ArrayList<>();
        if(transactionType.equals("save")){
            for(var itemCode: codeFromPayloadList) {
                if(mapInTransitStorageFromDatabase.containsKey(itemCode)){ // if data from payload also exist in database
                    continue;
                }
                var storageItemFromPayload = mapStorageFromPayload.get(itemCode);
                var newInTransitStorage = new InvInTransitStorage();

                newInTransitStorage.setStorageId(storageItemFromPayload.getId());
                newInTransitStorage.setStagingJobLocationId(stagingJobLocationId);
                newInTransitStorage.setStorageType(storageItemFromPayload.getItemType());
                newInTransitStorage.setStorageCode(storageItemFromPayload.getCode());
                newInTransitStorage.setPreviousUsageStatus(storageItemFromPayload.getUsageStatus());
                newInTransitStorage.setCreatedBy(email);
                newInTransitStorage.setUpdatedBy(email);
                newInTransitStorage.setIsActive(true);

                if(storageItemFromPayload.getItemType().equals(LOCATION_CONTAINER_ITEM_TYPE)){
                    inTransitContainerIdList.add(storageItemFromPayload.getId());
                } else if (storageItemFromPayload.getItemType().equals(LOCATION_PALLET_ITEM_TYPE)){
                    inTransitPalletIdList.add(storageItemFromPayload.getId());
                }

                mapInTransitStorageFromDatabase.put(itemCode, newInTransitStorage);
            }

            if(Utilities.isNotBlank(mapInTransitStorageFromDatabase)){
                invInTransitStorageDao.saveAll(new ArrayList<>(mapInTransitStorageFromDatabase.values()));
            }
        }


        var response = this.updateUsageStatusStorage(freeContainerIdList, usedContainerIdList, inTransitContainerIdList,
                freePalletIdList, usedPalletIdList, inTransitPalletIdList);
        return response;
    }

    private DataResponse updateUsageStatusStorage(List<Long> freeContainerIdList, List<Long> usedContainerIdList,
                                                  List<Long> inTransitContainerIdList, List<Long> freePalletIdList,
                                                  List<Long> usedPalletIdList, List<Long> inTransitPalletIdList) {

        List<Long> updatedPalletList = new ArrayList<>();
        List<Long> updatedContainerList = new ArrayList<>();
        if(Utilities.isNotBlank(usedPalletIdList) && Utilities.isNotBlank(freePalletIdList)){
            updatedPalletList = Stream.concat(usedPalletIdList.stream(),
                    freePalletIdList.stream()).collect(Collectors.toList());
        }
        if (Utilities.isNotBlank(usedContainerIdList) && Utilities.isNotBlank(freeContainerIdList)) {
            updatedContainerList = Stream.concat(usedContainerIdList.stream(),
                    freeContainerIdList.stream()).collect(Collectors.toList());
        }

        if(Utilities.isNotBlank(freeContainerIdList)) {
            storageContainerService.updateContainerUsageStatus(freeContainerIdList, STORAGE_USAGE_STATUS_FREE);
        }
        if(Utilities.isNotBlank(usedContainerIdList)) {
            storageContainerService.updateContainerUsageStatus(usedContainerIdList, STORAGE_USAGE_STATUS_USED);
        }

        if(Utilities.isNotBlank(inTransitContainerIdList)) {
            storageContainerService.updateContainerUsageStatus(inTransitContainerIdList, STORAGE_USAGE_STATUS_IN_TRANSIT);
            updatedContainerList = Stream.concat(updatedContainerList.stream(),
                    inTransitContainerIdList.stream()).collect(Collectors.toList());
        }

        if(Utilities.isNotBlank(freePalletIdList)) {
            storagePalletService.updatePalletUsageStatus(freePalletIdList, STORAGE_USAGE_STATUS_FREE);

        }
        if(Utilities.isNotBlank(usedPalletIdList)) {
            storagePalletService.updatePalletUsageStatus(usedPalletIdList, STORAGE_USAGE_STATUS_USED);

        }
        if(Utilities.isNotBlank(inTransitPalletIdList)) {
            storagePalletService.updatePalletUsageStatus(inTransitPalletIdList, STORAGE_USAGE_STATUS_IN_TRANSIT);
            updatedPalletList = Stream.concat(updatedPalletList.stream(),
                    inTransitPalletIdList.stream()).collect(Collectors.toList());
        }

        var updatedStorageDto = new UpdatedStorageDto();
        updatedStorageDto.setPalleIdList(updatedPalletList);
        updatedStorageDto.setContainerIdList(updatedContainerList);
        updatedStorageDto.setShelfIdList(new ArrayList<>());

        var response = new DataResponse();
        response.setData(updatedStorageDto);
        response.setIsSuccess(true);
        response.setIsSubmitted(true);
        return response;
    }

    private String getAreaNames(List<String> areaIdListString, List<Integer> areaIdListNumber, Map<Long, String> areaNameMap) {
        String areaNames = "";
        if(Utilities.isNotBlank(areaIdListString) && areaIdListString.size() > 0) {
            List<String> areaNameList = new ArrayList<>();
            areaIdListString.stream().forEach((a) -> {
                areaNameList.add(areaNameMap.get(Long.parseLong(a)));
            });
            areaNames = areaNameList.stream().collect(Collectors.joining(", "));
        }

        if(Utilities.isNotBlank(areaIdListNumber) && areaIdListNumber.size() > 0) {
            List<String> areaNameList = new ArrayList<>();
            areaIdListNumber.stream().forEach((a) -> {
                areaNameList.add(areaNameMap.get(Long.valueOf(a)));
            });
            areaNames = String.join(", ", areaNameList);
        }
        return areaNames;
    }



    private List<InvStagingLocation> mapStagingLocationFromPayload(MovementScanDto payload, Long jobId, String email) {

        List<InvStagingLocation> invStagingLocationList = new ArrayList<>();

        Long sourceShelfId = null;
        Long sourceShelfAreaId = null;
        Long sourcePalletId = null;
        Long sourcePalletAreaId = null;

        if (Utilities.isNotBlank(payload.getSourceScanItem().getPallet())) {
            sourcePalletId = payload.getSourceScanItem().getPallet().getId();
            sourcePalletAreaId = payload.getSourceScanItem().getPallet().getAreaId();
        }

        if (Utilities.isNotBlank(payload.getSourceScanItem().getShelf())) {
            sourceShelfId = payload.getSourceScanItem().getShelf().getId();
            sourceShelfAreaId = payload.getSourceScanItem().getShelf().getAreaId();
        }


        var containerSourceList = payload.getSourceScanItem().getContainerList();

        Long destShelfId = null;
        Long destShelfAreaId = null;


        Long destPalletId = null;
        Long destPalletAreaId = null;

        Map<String, LocationScanDto> containerDestinationMap = new HashMap<>();

        if(Utilities.isNotBlank(payload.getDestinationScanItem())){

            var destShelf = payload.getDestinationScanItem().getShelf();
            if (Utilities.isNotBlank(destShelf)) {
                destShelfId = destShelf.getId();
                destShelfAreaId = destShelf.getAreaId();
            }

            var destPallet = payload.getDestinationScanItem().getPallet();
            if (Utilities.isNotBlank(destPallet)){
                destPalletId = destPallet.getId();
                destPalletAreaId = destPallet.getAreaId();
            }

            var destContainerList = payload.getDestinationScanItem().getContainerList();
            if(Utilities.isNotBlank(destContainerList)) {
                containerDestinationMap = destContainerList.stream().
                        collect(Collectors.toMap(LocationScanDto::getCode, Function.identity()));
            }
        }

        if(Utilities.isBlank(containerSourceList)){
            var invStagingLocation = new InvStagingLocation();
            invStagingLocation.setPalletSource(sourcePalletId);
            if(Utilities.isNotBlank(sourcePalletAreaId)) {
                invStagingLocation.setAreaPalletSource(sourcePalletAreaId);
            }
            invStagingLocation.setShelfSource(sourceShelfId);
            if(Utilities.isNotBlank(sourceShelfAreaId)) {
                invStagingLocation.setAreaShelfSource(sourceShelfAreaId);
            }

            invStagingLocation.setShelfDestination(destShelfId);
            invStagingLocation.setAreaShelfDestination(destShelfAreaId);
            invStagingLocation.setPalletDestination(destPalletId);
            invStagingLocation.setAreaPalletDestination(destPalletAreaId);
            invStagingLocation.setJobId(jobId);
            invStagingLocation.setIsActive(true);
            invStagingLocation.setCodeTransaction(CODE_TRANSACTION_STOCK_MOVEMENT);
            invStagingLocation.setIsCompleted(false);
            invStagingLocation.setUpdatedBy(email);
            if(Utilities.isBlank(invStagingLocation.getCreatedBy())) {
                invStagingLocation.setCreatedBy(email);
            }
            invStagingLocationList.add(invStagingLocation);
            return invStagingLocationList;
        }

        for(LocationScanDto sourceContainer : containerSourceList){

            var invStagingLocation = new InvStagingLocation();
            if(Utilities.isNotBlank(sourceShelfAreaId)) {
                invStagingLocation.setAreaShelfSource(sourceShelfAreaId);

            }
            if(Utilities.isNotBlank(sourceShelfId)) {
                invStagingLocation.setShelfSource(sourceShelfId);
            }

            if(Utilities.isNotBlank(sourcePalletId)) {
                invStagingLocation.setPalletSource(sourcePalletId);
            }
            if(Utilities.isNotBlank(sourcePalletAreaId)) {
                invStagingLocation.setAreaPalletSource(sourcePalletAreaId);
            }
            if(Utilities.isNotBlank(sourceContainer.getSkuList())) {
                var skuSource = sourceContainer.getSkuList().get(0);
                var isFromOtherContainerSource = !skuSource.getFromContainerId().equals(sourceContainer.getId());
                if(Utilities.isNotBlank(skuSource.getFromContainerId()) && isFromOtherContainerSource) {
                    invStagingLocation.setContainerSource(skuSource.getFromContainerId());
                    invStagingLocation.setAreaContainerSource(skuSource.getAreaId());
                    invStagingLocation.setFreeContainerSource(sourceContainer.getId());
                    invStagingLocation.setAreaFreeContainerSource(sourceContainer.getAreaId());
                } else {
                    invStagingLocation.setContainerSource(sourceContainer.getId());
                    invStagingLocation.setAreaContainerSource(sourceContainer.getAreaId());
                }
                invStagingLocation.setUom(sourceContainer.getSkuList().get(0).getUom());
                invStagingLocation.setQty(sourceContainer.getSkuList().get(0).getInitialWeight());
                invStagingLocation.setSummariesSource(sourceContainer.getSkuList().get(0).getSummariesId());
            } else if (Utilities.isNotBlank(sourceContainer)){
                invStagingLocation.setContainerSource(sourceContainer.getId());
                invStagingLocation.setAreaContainerSource(sourceContainer.getAreaId());
            }
            var containerDestination = containerDestinationMap.get(sourceContainer.getCode());

            if(Utilities.isNotBlank(containerDestination)) {
                if(Utilities.isNotBlank(containerDestination.getSkuList())) {
                    var skuDest = containerDestination.getSkuList().get(0);
                    var isFromOtherContainerDest = !skuDest.getFromContainerId().equals(containerDestination.getId());
                    if(Utilities.isNotBlank(skuDest.getFromContainerId()) && isFromOtherContainerDest) {
                        invStagingLocation.setContainerDestination(skuDest.getFromContainerId());
                        invStagingLocation.setAreaContainerDestination(skuDest.getAreaId());
                        invStagingLocation.setAreaFreeContainerDestination(containerDestination.getAreaId());
                        invStagingLocation.setFreeContainerDestination(containerDestination.getId());
                    } else {
                        invStagingLocation.setContainerDestination(containerDestination.getId());
                        invStagingLocation.setAreaContainerDestination(containerDestination.getAreaId());
                    }
                    invStagingLocation.setSummariesDestination(sourceContainer.getSkuList().get(0).getSummariesId());
                } else if(Utilities.isNotBlank(containerDestination)){
                    invStagingLocation.setContainerDestination(containerDestination.getId());
                    invStagingLocation.setAreaContainerDestination(containerDestination.getAreaId());
                }
            }

            invStagingLocation.setShelfDestination(destShelfId);
            invStagingLocation.setAreaShelfDestination(destShelfAreaId);
            invStagingLocation.setPalletDestination(destPalletId);
            invStagingLocation.setAreaPalletDestination(destPalletAreaId);
            invStagingLocation.setJobId(jobId);

            if(Utilities.isNotBlank(containerDestination)) {
                if(Utilities.isNotBlank(containerDestination.getSkuList())) {
                    invStagingLocation.setUom(sourceContainer.getSkuList().get(0).getUom());
                    invStagingLocation.setQty(sourceContainer.getSkuList().get(0).getInitialWeight());
                    invStagingLocation.setSummariesSource(sourceContainer.getSkuList().get(0).getSummariesId());
                }
            }

            invStagingLocation.setIsActive(true);
            invStagingLocation.setCodeTransaction(CODE_TRANSACTION_STOCK_MOVEMENT);
            invStagingLocation.setIsCompleted(false);
            invStagingLocation.setUpdatedBy(email);
            if(Utilities.isBlank(invStagingLocation.getCreatedBy())) {
                invStagingLocation.setCreatedBy(email);
            }
            invStagingLocationList.add(invStagingLocation);
        }

        return invStagingLocationList;
    }

    private InvStagingJobLocation mappingLocationStagingJobFromPayload(MovementScanDto payload, String email) {
        var locationStagingJob = new InvStagingJobLocation();
        if(Utilities.isBlank(payload.getJobId())) {
            locationStagingJob.setTransactionNumber(payload.getTransactionNumber());
        } else {
            var findedJob = invStagingJobLocationDao.findById(payload.getJobId());
            if(Utilities.isBlank(findedJob))
                return null;
            locationStagingJob = findedJob;
        }
        Long totalPallet = 0L;
        Long totalContainer = 0L;
        var palletSource = payload.getSourceScanItem().getPallet();
        if(Utilities.isNotBlank(palletSource)){
            totalPallet = 1L;
        }
        locationStagingJob.setWarehouseUuid(payload.getWarehouseUuid());
        locationStagingJob.setTransactionStatus(payload.getTransactionStatus());
        locationStagingJob.setCodeTransaction(CODE_TRANSACTION_STOCK_MOVEMENT);
        locationStagingJob.setIsActive(true);
        if(Utilities.isNotBlank(payload.getSourceScanItem().getContainerList())) {
           totalContainer = Long.valueOf(payload.getSourceScanItem().getContainerList().size());
        }

        locationStagingJob.setTotalContainer(totalContainer);
        locationStagingJob.setTotalPallet(totalPallet);
        locationStagingJob.setPausedAt(new Date());
        locationStagingJob.setUpdatedBy(email);
        locationStagingJob.setCreatedBy(email);

        Map<String, Object> areaMap = new HashMap<>();
        if(Utilities.isNotBlank(payload.getSourceScanItem().getContainerList())){
            for(LocationScanDto containerSource : payload.getSourceScanItem().getContainerList()) {
                List<Long> areaSource = new ArrayList<>();
                if(Utilities.isNotBlank(containerSource.getAreaId())){
                    areaSource.add(containerSource.getAreaId());
                }
                if(Utilities.isNotBlank(containerSource.getSkuList())){
                    if (containerSource.getSkuList().size() > 0) {
                        areaSource.add(containerSource.getSkuList().get(0).getAreaId());
                    }
                }

                areaMap.put("source", areaSource.stream().distinct().collect(Collectors.toList()));
            }
        } else if(Utilities.isNotBlank(payload.getSourceScanItem().getPallet())) {
            List<Long> areaSource = new ArrayList<>();
            if(Utilities.isNotBlank(palletSource.getAreaId())){
                areaSource.add(palletSource.getAreaId());
            }
            areaMap.put("source", areaSource.stream().distinct().collect(Collectors.toList()));
        }
        if(Utilities.isNotBlank(payload.getDestinationScanItem())) {
            var shelfDest = payload.getDestinationScanItem().getShelf();
            if(Utilities.isNotBlank(shelfDest)) {
                List<Long> areaDestinationList = new ArrayList<>();
                areaDestinationList.add(shelfDest.getAreaId());
                areaMap.put("destination", areaDestinationList.stream().distinct().collect(Collectors.toList()));
            }
            var containerDestinationList = payload.getDestinationScanItem().getContainerList();
            if(Utilities.isNotBlank(containerDestinationList)) {
                locationStagingJob.setTotalContainer(Long.valueOf(containerDestinationList.size()));
            }
            var palletDestination = payload.getDestinationScanItem().getPallet();
            if(Utilities.isNotBlank(palletDestination)) {
                locationStagingJob.setTotalPallet(1L);
            }
        }
        locationStagingJob.setArea(areaMap);
        return locationStagingJob;
    }

    private LocationScanDto getShelfPausedMovementDetail(StagingLocation stagingLocation, Map<Long, String> areaNameMap) {
        var shelf = new LocationScanDto();
        shelf.setId(stagingLocation.getShelfId());
        shelf.setCode(stagingLocation.getShelfCode());
        shelf.setAreaId(stagingLocation.getAreaShelfId());
        shelf.setUsageStatus(stagingLocation.getShelfUsageStatus());
        shelf.setItemType(Constants.LOCATION_SHELF_ITEM_TYPE);
        shelf.setLastUpdate(stagingLocation.getShelfUpdatedAt().getTime());
        var shelfAreaName = areaNameMap.get(shelf.getAreaId());
        shelf.setAreaName(shelfAreaName);
        return shelf;
    }

    private LocationScanDto getPalletPausedMovementDetail(StagingLocation stagingLocation, Map<Long, String> areaNameMap) {
        var pallet = new LocationScanDto();
        pallet.setId(stagingLocation.getPalletId());
        pallet.setCode(stagingLocation.getPalletCode());
        pallet.setAreaId(stagingLocation.getAreaPalletId());
        pallet.setUsageStatus(stagingLocation.getPalletUsageStatus());
        pallet.setItemType(Constants.LOCATION_PALLET_ITEM_TYPE);
        pallet.setLastUpdate(stagingLocation.getPalletUpdatedAt().getTime());
        var palletAreaName = areaNameMap.get(pallet.getAreaId());
        pallet.setAreaName(palletAreaName);
        return pallet;
    }


    private List<LocationScanDto> getContainerListPausedMovementDetail(List<StagingLocation> stagingLocationList,
                                                                       Map<Long, String> areaNameMap) {
        List<LocationScanDto> containerList = new ArrayList<>();

        for(var stagingLocation: stagingLocationList) {
            var containerScan = new LocationScanDto();


            if(Utilities.isNotBlank(stagingLocation.getUom())) {
                containerScan.setUom(stagingLocation.getUom());
            }
            if(Utilities.isNotBlank(stagingLocation.getFreeContainerId())) {
                containerScan.setItemType(Constants.LOCATION_CONTAINER_ITEM_TYPE);
                containerScan.setId(stagingLocation.getFreeContainerId());
                containerScan.setCode(stagingLocation.getFreeContainerCode());
                containerScan.setUsageStatus(stagingLocation.getFreeContainerUsageStatus());
                containerScan.setAreaName(areaNameMap.get(stagingLocation.getAreaFreeContainerId()));
                containerScan.setAreaId(stagingLocation.getAreaFreeContainerId());
                containerScan.setLastUpdate(stagingLocation.getFreeContainerUpdatedAt().getTime());

            } else if(Utilities.isNotBlank(stagingLocation.getContainerId())) {
                containerScan.setItemType(Constants.LOCATION_CONTAINER_ITEM_TYPE);
                containerScan.setId(stagingLocation.getContainerId());
                containerScan.setCode(stagingLocation.getContainerCode());
                containerScan.setUsageStatus(stagingLocation.getContainerUsageStatus());
                containerScan.setAreaName(areaNameMap.get(stagingLocation.getAreaContainerId()));
                containerScan.setAreaId(stagingLocation.getAreaContainerId());
                containerScan.setLastUpdate(stagingLocation.getContainerUpdatedAt().getTime());
            }
            if(Utilities.isNotBlank(stagingLocation.getSkuUuid())){
                List<LocationSkuSummariesScanDto> skuList = new ArrayList<>();
                var skuUuid = stagingLocation.getSkuUuid();
                var ossSkuSearchResult = ossService.getSkuForId(skuUuid);

                LocationSkuSummariesScanDto sku = new LocationSkuSummariesScanDto(
                        skuUuid, ossSkuSearchResult.getSkuData().getSkuNumber(),
                        ossSkuSearchResult.getSkuData().getSkuDescription(),
                        stagingLocation.getWmsPoSkuCode(), stagingLocation.getSummaries(),
                        stagingLocation.getExpiryDate().getTime(), stagingLocation.getQty(),
                        stagingLocation.getSupplierName(),
                        stagingLocation.getUom(),
                        Constants.LOCATION_SKU_ITEM_TYPE,
                        stagingLocation.getAreaContainerId(),
                        areaNameMap.get(stagingLocation.getAreaContainerId()),
                        stagingLocation.getContainerCode(),
                        stagingLocation.getContainerId());

                skuList.add(sku);
                containerScan.setSkuList(skuList);
            }
            if(Utilities.isNotBlank(containerScan.getId())) {
                containerList.add(containerScan);
            }

        }
        if(containerList.size() < 1) {
            return null;
        }
        return containerList;
    }

    private ScanItem scanContainerByCode(ContainerSummariesDto containerSummariesDto) {
        List<LocationSkuSummariesScanDto> skuList = new ArrayList<>();
        if (Utilities.isBlank(containerSummariesDto)) {
            return null;
        }
        ScanItem responseData = new ScanItem();
        responseData.setShelf(null);
        responseData.setPallet(null);

        List<LocationScanDto> containerList = new ArrayList<>();

        var containerData = new LocationScanDto();
        containerData.setCode(containerSummariesDto.getCode());
        containerData.setId(containerSummariesDto.getId());
        containerData.setSkuList(new ArrayList<>());
        containerData.setItemType(LOCATION_CONTAINER_ITEM_TYPE);
        containerData.setUsageStatus(containerSummariesDto.getUsageStatus());
        containerData.setLastUpdate(containerSummariesDto.getLastUpdate());

        var locationScan = invLocationTaggingDao.getLocationContainer(containerSummariesDto.getId());
        if(Utilities.isBlank(locationScan)) {
            containerList.add(containerData);
            responseData.setContainerList(containerList);
            return responseData;
        }

        var locationSkuSummariesScan = invLocationTaggingDao.
                getSkuLocationSummariesBySummariesIdAndContainerId(locationScan.getSummariesId(),
                        containerSummariesDto.getId());

        if(Utilities.isBlank(locationSkuSummariesScan)) {
            containerList.add(containerData);
            responseData.setContainerList(containerList);
            return responseData;
        }

        var skuFromOss = ossService.getSkuForId(locationSkuSummariesScan.getSkuUuid());
        var locationSkuSummariesScanDto = getLocationSkuSummariesScanDto(
                locationSkuSummariesScan,
                locationScan,
                skuFromOss);

        skuList.add(locationSkuSummariesScanDto);
        containerData.setSkuList(skuList);
        containerData.setUom(locationSkuSummariesScan.getUom());
        containerData.setAreaName(locationScan.getAreaName());
        containerData.setAreaId(locationScan.getAreaId());
        containerList.add(containerData);
        responseData.setContainerList(containerList);
        return responseData;

    }

    private ScanItem scanPalletByCode(PalletSummariesDto palletSummariesDto, String warehouseUuid) {

        if(Utilities.isBlank(palletSummariesDto)){
            return null;
        }
        var responseData = new ScanItem();
        List<LocationSkuSummariesScanDto> skuList = new ArrayList<>();
        responseData.setContainerList(new ArrayList<>());
        responseData.setPallet(null);

        LocationScanDto palletData = this.getLocationScanDto(palletSummariesDto);

        var areaNameMap = this.mappingAreaNames(warehouseUuid);

        var locationTaggingList = invLocationTaggingDao.findByPalletAndIsActiveTrue(palletSummariesDto.getId());
        if(Utilities.isBlank(locationTaggingList)) {
            palletData.setSkuList(skuList);
            responseData.setPallet(palletData);
            responseData.setShelf(null);
            responseData.setContainerList(null);
            return responseData;
        }

        var palletAreaId = locationTaggingList.get(0).getAreaId();
        var palletAreaName = areaNameMap.get(palletAreaId);

        palletData.setAreaId(palletAreaId);
        palletData.setAreaName(palletAreaName);
        palletData.setSkuList(skuList);
        palletData.setLastUpdate(palletSummariesDto.getLastUpdate());

        // get all containers in pallet
        Map<Long, Long> mapContainerArea = new HashMap<>(); // (KEY: id container, VALUE: id area)
        Map<Long, String> mapContainerUom = new HashMap<>(); // (KEY: id container, VALUE: uom)
        Map<Long, Long> mapContainerSummaries = new HashMap<>();// (KEY: id container, VALUE: id summaries)
        Map<Long, Double> mapContainerInitialWeight = new HashMap<>();
        List<Long> containerIdList = new ArrayList<>();
        List<Long> summariesIdList = new ArrayList<>();
        for(var locationTagging: locationTaggingList) {
            if(Utilities.isNotBlank(locationTagging.getContainer())) {
                var areaId = locationTagging.getAreaId();
                if(Utilities.isNotBlank(areaId)){
                    mapContainerArea.put(locationTagging.getContainer(), locationTagging.getAreaId());
                }
                if(Utilities.isNotBlank(locationTagging.getUom())){
                    mapContainerUom.put(locationTagging.getContainer(), locationTagging.getUom());
                }
                if(Utilities.isNotBlank(locationTagging.getQty())){
                    mapContainerInitialWeight.put(locationTagging.getContainer(), locationTagging.getQty());
                }

                containerIdList.add(locationTagging.getContainer());
                if(Utilities.isNotBlank(locationTagging.getSummaries())) {
                    mapContainerSummaries.put(locationTagging.getContainer(), locationTagging.getSummaries());
                }
            }

        }
        if(Utilities.isNotBlank(mapContainerSummaries)) {
            summariesIdList = mapContainerSummaries.values().stream().collect(Collectors.toList());
        }

        var shelfId = locationTaggingList.get(0).getShelf();

        BlockingQueue<List<LocationScanDto>> queue = new LinkedBlockingQueue<>(3);

        QueueProducer queueProducerContainer = new QueueProducer(
                LOCATION_CONTAINER_ITEM_TYPE, warehouseUuid, queue,
                containerIdList, null, null, areaNameMap
        );

        QueueProducer queueProducerShelf = new QueueProducer(
                LOCATION_SHELF_ITEM_TYPE, warehouseUuid, queue,
                null, null, shelfId, areaNameMap
        );

        QueueProducer queueProducerSku = new QueueProducer(
                LOCATION_SKU_ITEM_TYPE, warehouseUuid, queue,
                null, summariesIdList, null, areaNameMap
        );

        new Thread(queueProducerContainer).start();
        new Thread(queueProducerShelf).start();
        new Thread(queueProducerSku).start();

        int counter = 0;
        LocationScanDto shelfData = null;
        List<LocationScanDto> containerListData = null;
        Map<Long, List<LocationSkuSummariesScanDto>> mapSummariesSku = new HashMap<>();
        while(true) {
            try {
                List<LocationScanDto> itemList = queue.take();
                if(Utilities.isNotBlank(itemList)) {
                    var item = itemList.get(0);
                    if (item.getItemType().equals(LOCATION_SHELF_ITEM_TYPE)){
                        shelfData = item;
                    } else if (item.getItemType().equals(LOCATION_CONTAINER_ITEM_TYPE)){
                        containerListData = itemList;
                    } else if(item.getItemType().equals(LOCATION_SKU_ITEM_TYPE)){
                        mapSummariesSku.put(item.getId(), item.getSkuList());
                    }
                }
                counter++;
            } catch (InterruptedException exception){
                System.out.println("Consume failed");
            }
            if(counter >= 3) {
                break;
            }
        }

        if(Utilities.isNotBlank(shelfData)){
            responseData.setShelf(shelfData);
        }
        List<LocationScanDto> containerList = new ArrayList<>();
        if(Utilities.isNotBlank(containerListData)){

            for(var container: containerListData) {
                var containerAreaId = mapContainerArea.get(container.getId());
                container.setAreaId(containerAreaId);
                container.setAreaName(areaNameMap.get(containerAreaId));
                container.setUom(mapContainerUom.get(containerAreaId));
                if(Utilities.isNotBlank(mapSummariesSku)) {
                    List<LocationSkuSummariesScanDto> locationSkuSummariesList = new ArrayList<>();
                    var summariesId = mapContainerSummaries.getOrDefault(container.getId(),0L);
                    if(summariesId > 0) {
                        var locationSkuSummaries = mapSummariesSku.get(summariesId);
                        if(Utilities.isNotBlank(locationSkuSummaries)) {
                            var skuData = locationSkuSummaries.get(0);
                            var skuNew = new LocationSkuSummariesScanDto();
                            skuNew.setSkuNumber(skuData.getSkuNumber());
                            skuNew.setSkuUuid(skuData.getSkuUuid());
                            skuNew.setItemType(LOCATION_SKU_ITEM_TYPE);
                            skuNew.setSkuDescription(skuData.getSkuDescription());
                            skuNew.setUom(skuData.getUom());
                            skuNew.setWmsPoSkuCode(skuData.getWmsPoSkuCode());
                            skuNew.setSummariesId(skuData.getSummariesId());
                            skuNew.setExpiryDate(skuData.getExpiryDate());
                            skuNew.setSupplierName(skuData.getSupplierName());
                            skuNew.setAreaId(skuData.getAreaId());
                            skuNew.setAreaName(skuData.getAreaName());
                            skuNew.setFromContainer(container.getCode());
                            skuNew.setFromContainerId(container.getId());
                            skuNew.setInitialWeight(mapContainerInitialWeight.getOrDefault(container.getId(), 0.0));
                            locationSkuSummariesList.add(skuNew);
                            container.setSkuList(locationSkuSummariesList);
                        }
                    }

                }
                containerList.add(container);

            }
            responseData.setContainerList(containerList);
        }
        responseData.setPallet(palletData);
        return responseData;
    }

    private ScanItem scanShelfByCode(ShelfSummariesDto shelfSummariesDto) {
        List<LocationSkuSummariesScanDto> skuList = new ArrayList<>();
        var responseData = new ScanItem();
        responseData.setContainerList(new ArrayList<>());
        responseData.setPallet(null);

        if(Utilities.isBlank(shelfSummariesDto)){
            return null;
        }

        var shelfData = new LocationScanDto();
        shelfData.setAreaId(Long.valueOf(shelfSummariesDto.getArea().getValue()));
        shelfData.setAreaName(shelfSummariesDto.getArea().getLabel());
        shelfData.setId(shelfSummariesDto.getId());
        shelfData.setCode(shelfSummariesDto.getCode());
        shelfData.setUsageStatus(shelfSummariesDto.getUsageStatus());
        shelfData.setItemType(LOCATION_SHELF_ITEM_TYPE);
        shelfData.setLastUpdate(shelfSummariesDto.getLastUpdate());
        shelfData.setSkuList(new ArrayList<>());
        responseData.setShelf(shelfData);

        return responseData;


    }

    private LocationScanDto getLocationScanDto(LocationScan locationScan, String itemType,
                                              String usageStatus, Long lastUpdate,
                                              List<LocationSkuSummariesScanDto> skuList) {
        var locationScanDto = new LocationScanDto();
        locationScanDto.setId(locationScan.getId());
        locationScanDto.setCode(locationScan.getCode());
        locationScanDto.setParentCode(locationScan.getParentCode());
        locationScanDto.setItemType(itemType);
        locationScanDto.setAreaId(locationScan.getAreaId());
        locationScanDto.setAreaName(locationScan.getAreaName());
        locationScanDto.setUom(locationScan.getUom());
        locationScanDto.setUsageStatus(usageStatus);
        locationScanDto.setSkuList(skuList);
        locationScanDto.setLastUpdate(lastUpdate);
        return locationScanDto;
    }

    private LocationScanDto getLocationScanDto(PalletSummariesDto pallet) {
        var item = new LocationScanDto();
        item.setId(pallet.getId());
        item.setItemType(LOCATION_PALLET_ITEM_TYPE);
        item.setUsageStatus(pallet.getUsageStatus());
        item.setCode(pallet.getCode());
        return item;
    }



    private LocationSkuSummariesScanDto getLocationSkuSummariesScanDto(LocationSkuSummariesScan locationSkuSummariesScan, LocationScan locationScan,
                                                                      SkuByIdResponse skuByIdResponseFromOss){
        if(Utilities.isBlank(locationSkuSummariesScan) || Utilities.isBlank(skuByIdResponseFromOss)) {
            return null;
        }

        var skuSummariesScanDto = new LocationSkuSummariesScanDto();
        skuSummariesScanDto.setSummariesId(locationSkuSummariesScan.getId());
        skuSummariesScanDto.setSkuUuid(locationSkuSummariesScan.getSkuUuid());
        skuSummariesScanDto.setSkuNumber(skuByIdResponseFromOss.getSkuData().getSkuNumber());
        skuSummariesScanDto.setSkuDescription(skuByIdResponseFromOss.getSkuData().getSkuDescription());
        skuSummariesScanDto.setExpiryDate(locationSkuSummariesScan.getExpiryDate().getTime());
        skuSummariesScanDto.setInitialWeight(locationSkuSummariesScan.getQty());
        skuSummariesScanDto.setSupplierName(locationSkuSummariesScan.getSupplierName());
        skuSummariesScanDto.setUom(locationSkuSummariesScan.getUom());
        skuSummariesScanDto.setWmsPoSkuCode(locationSkuSummariesScan.getWmsPoSkuCode());
        skuSummariesScanDto.setItemType(Constants.LOCATION_SKU_ITEM_TYPE);
        skuSummariesScanDto.setAreaId(locationScan.getAreaId());
        skuSummariesScanDto.setAreaName(locationScan.getAreaName());
        skuSummariesScanDto.setFromContainer(locationScan.getCode());
        skuSummariesScanDto.setFromContainerId(locationScan.getId());
        return skuSummariesScanDto;
    }

    private Map<Long, String> mappingAreaNames(String warehouseUuid) {
        var areaList = invWarehouseAreaDao.findAreaByWarehouseUuid(warehouseUuid);
        if(Utilities.isBlank(areaList)) {
            return null;
        }

        var areaNameMap = areaList.stream().
                collect(Collectors.toMap(InvWarehouseArea::getId, InvWarehouseArea::getAreaName));

        return areaNameMap;
    }

    public Date determineTargetMovement() {
        var createdDate = Utilities.getCurrentDateTime();
        Date todayAtCutOffHour = Utilities.getTodayAt(propertyConfig.getStockMovementCutOffHour());

        if(createdDate.before(todayAtCutOffHour)) {
            return Utilities.getTodayDate();
        } else {
            return Utilities.getTomorrowDate();
        }
    }



    private class QueueProducer implements Runnable {
        private List<Long> skuIdList, containerIdList;
        private Long shelfId;
        private String searchItem, warehouseUuid;
        private BlockingQueue<List<LocationScanDto>> blockingQueue;
        private Map<Long, String> areaNameMap;

        private String codeStorage;
        private BlockingQueue<Map<Long, StorageSearch>> searchStorageQueue;

        QueueProducer(String searchItem, String warehouseUuid, BlockingQueue<List<LocationScanDto>> blockingQueue,
                      List<Long> containerIdList, List<Long> skuIdList, Long shelfId, Map<Long, String> areaNameMap) {
            this.searchItem = searchItem;
            this.blockingQueue = blockingQueue;
            this.skuIdList = skuIdList;
            this.containerIdList = containerIdList;
            this.shelfId = shelfId;
            this.warehouseUuid = warehouseUuid;
            this.areaNameMap = areaNameMap;
        }
        private QueueProducer(String searchItem, String codeStorage,
                              BlockingQueue<Map<Long, StorageSearch>> searchStorageQueue, String warehouseUuid) {
            this.searchItem = searchItem;
            this.codeStorage = codeStorage;
            this.searchStorageQueue = searchStorageQueue;
            this.warehouseUuid = warehouseUuid;
        }

        @Override
        public void run() {
            List<LocationScanDto> locationScanDtoList= new ArrayList<>();

            if(searchItem.equals(LOCATION_SKU_ITEM_TYPE)) {
                if(Utilities.isBlank(skuIdList)) {
                    blockingQueue.add(locationScanDtoList);
                    return;
                }
                var invSummariesList = invInventorySummariesDao.findByIdInAndIsActiveTrue(skuIdList);

                for(var invSummaries: invSummariesList) {
                    var skuFromOss = ossService.getSkuForId(invSummaries.getSkuUuid());
                    var locationScanDto = new LocationScanDto();
                    var skuData = new LocationSkuSummariesScanDto();
                    skuData.setSummariesId(invSummaries.getId());
                    skuData.setWmsPoSkuCode(invSummaries.getWmsPoSkuCode());
                    skuData.setSkuNumber(skuFromOss.getSkuData().getSkuNumber());
                    skuData.setSkuUuid(invSummaries.getSkuUuid());
                    skuData.setSkuDescription(skuFromOss.getSkuData().getSkuDescription());
                    skuData.setExpiryDate(invSummaries.getExpiryDate().getTime());
                    skuData.setSupplierName(invSummaries.getSupplierName());
                    skuData.setUom(invSummaries.getUom());
                    skuData.setAreaId(invSummaries.getArea().getId());
                    skuData.setAreaName(areaNameMap.get(invSummaries.getArea().getId()));
                    skuData.setItemType(LOCATION_SKU_ITEM_TYPE);
                    List<LocationSkuSummariesScanDto> skuList = new ArrayList<>();
                    skuList.add(skuData);
                    locationScanDto.setSkuList(skuList);
                    locationScanDto.setId(invSummaries.getId());
                    locationScanDto.setItemType(LOCATION_SKU_ITEM_TYPE);
                    locationScanDtoList.add(locationScanDto);
                }

                blockingQueue.add(locationScanDtoList);
                return;
            }
            if(searchItem.equals(LOCATION_CONTAINER_ITEM_TYPE)) {
                var containerList = storageContainerService.getContainerByIdListAndWarehouse(warehouseUuid, containerIdList);
                if(Utilities.isNotBlank(containerList)) {
                    for(var container: containerList) {
                        var containerData = new LocationScanDto();
                        containerData.setId(container.getId());
                        containerData.setCode(container.getContainerCode());
                        containerData.setUsageStatus(container.getUsageStatus());
                        containerData.setItemType(LOCATION_CONTAINER_ITEM_TYPE);
                        containerData.setLastUpdate(container.getUpdatedAt().getTime());
                        locationScanDtoList.add(containerData);
                    }
                }
                 
                blockingQueue.add(locationScanDtoList);
                return;
            }
            if(searchItem.equals(LOCATION_SHELF_ITEM_TYPE)) {
                if(Utilities.isNotBlank(shelfId)) {
                    var shelfSummaries = storageShelfService.getShelfSummariesDetail(shelfId);
                    if(Utilities.isNotBlank(shelfSummaries)){
                        var shelfData = new LocationScanDto();
                        shelfData.setId(shelfSummaries.getId());
                        shelfData.setCode(shelfSummaries.getCode());
                        var shelfAreaId = Long.valueOf(shelfSummaries.getArea().getValue());
                        shelfData.setAreaId(shelfAreaId);
                        shelfData.setAreaName(areaNameMap.get(shelfAreaId));
                        shelfData.setItemType(LOCATION_SHELF_ITEM_TYPE);
                        shelfData.setUsageStatus(shelfSummaries.getUsageStatus());
                        shelfData.setCode(shelfSummaries.getCode());
                        shelfData.setLastUpdate(shelfSummaries.getLastUpdate());
                        locationScanDtoList.add(shelfData);
                    }
                }

                blockingQueue.add(locationScanDtoList);
                return;
            }

            if(searchItem.equals(STORAGE_TYPE_CONTAINER)) {
                Map<Long, StorageSearch> containerMapping = new HashMap<>();
                var container = storageContainerService.getContainerSummariesDetail(codeStorage, warehouseUuid);
                if(Utilities.isNotBlank(container)) {
                    containerMapping.put(container.getId(), new StorageSearch(LOCATION_CONTAINER_ITEM_TYPE, container));

                } else {
                    containerMapping.put(0L, null);
                }
                searchStorageQueue.add(containerMapping);
            }

            if(searchItem.equals(STORAGE_TYPE_PALLET)) {
                Map<Long, StorageSearch> palletMapping = new HashMap<>();
                var palletSummaries = storagePalletService.getPalletSummariesDetail(codeStorage, warehouseUuid);
                if(Utilities.isBlank(palletSummaries)){
                    palletMapping.put(0L, null);
                } else {
                    palletMapping.put(palletSummaries.getId(), new StorageSearch(LOCATION_PALLET_ITEM_TYPE, palletSummaries));
                }
                searchStorageQueue.add(palletMapping);
            }

            if(searchItem.equals(STORAGE_TYPE_SHELF)) {
                Map<Long, StorageSearch> shelfMapping = new HashMap<>();
                var shelfSummaries = storageShelfService.getShelfSummariesDetail(codeStorage, warehouseUuid);
                if(Utilities.isBlank(shelfSummaries)){
                    shelfMapping.put(0L, null);
                } else {
                    shelfMapping.put(shelfSummaries.getId(), new StorageSearch(LOCATION_SHELF_ITEM_TYPE, shelfSummaries));
                }
                searchStorageQueue.add(shelfMapping);
            }

        }
    }
    private class StorageSearch {
        String itemType;
        ShelfSummariesDto shelf;
        PalletSummariesDto pallet;
        ContainerSummariesDto container;

        StorageSearch(String itemType, ShelfSummariesDto shelf){
            this.itemType = itemType;
            this.shelf = shelf;
        }

        StorageSearch(String itemType, PalletSummariesDto pallet){
            this.itemType = itemType;
            this.pallet = pallet;
        }

        StorageSearch(String itemType, ContainerSummariesDto container){
            this.itemType = itemType;
            this.container = container;
        }


    }
}
