package com.sayurbox.backend.service;


import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.*;
import com.sayurbox.backend.persistence.projection.*;
import com.sayurbox.backend.persistence.repository.InvCodeDescriptionRepository;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.response.SkuByIdResponse;
import com.sayurbox.backend.response.SkuGradeResponse;
import com.sayurbox.backend.response.SkuSummariesResponse;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.sayurbox.backend.util.Constants.*;


@Service
public class InventoryService extends BaseService {
    @Autowired
    private InvWarehouseAreaDao invWarehouseAreaDao;
    @Autowired
    private InvWarehouseAreaTypeDao invWarehouseAreaTypeDao;
    @Autowired
    private InvCodeDescriptionDao invCodeDescriptionDao;
    @Autowired
    private OssService ossService;
    @Autowired
    private WarehouseService warehouseService;
    @Autowired
    private InvCodeDescriptionRepository invCodeDescriptionRepository;
    @Autowired
    private StockBalanceService stockBalanceService;
    @Autowired
    private InvInventorySummariesDao invInventorySummariesDao;
    @Autowired
    private InvInventoryHistoryDao invInventoryHistoryDao;
    @Autowired
    private InvStagingJobDao invStagingJobDao;
    @Autowired
    private InvStagingDao invStagingDao;
    @Autowired
    private InvTargetRepackDao invTargetRepackDao;
    @Autowired
    private InvTargetMovementDao invTargetMovementDao;
    @Autowired
    private HttpService httpService;
    @Autowired
    private InvMenuDao invMenuDao;
    @Autowired
    private UserService userService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private InvLocationTaggingService locationTaggingService;


    public List<InvMenuDto> getAllActiveMenus() {
        List<InvMenuDto> listActiveMenu = new ArrayList<>();
        var activeMenus = invMenuDao.findAll();
        for (InvMenu menu : activeMenus) {
            var menuDto = new InvMenuDto(menu.getMenuCode(), menu.getMenuName());
            listActiveMenu.add(menuDto);
        }
        return listActiveMenu;
    }

    public InvInventorySummariesDto getSummaries(Long id) {
        var summaries = invInventorySummariesDao.get(id);
        return summaries != null ? summaries.toDto() : null;
    }

    public InvInventorySummariesDto getSummaries(String wmsPoSkuCode, String warehouse, InvWarehouseArea area, String skuUuid, String codeGrade, Date expiryDate) {
        var summaries = invInventorySummariesDao.get(wmsPoSkuCode, warehouse, area, skuUuid, codeGrade, expiryDate);
        return summaries != null ? summaries.toDto() : null;
    }

    public List<InvWarehouseAreaDto> getAreaByWarehouseUuid(String warehouseUuid, boolean includeStorage) {
        List<InvWarehouseAreaDto> listWarehouseAreDto = null;
        List<InvWarehouseArea> listOfwarehouseArea = this.invWarehouseAreaDao.findAreaByWarehouseUuid(warehouseUuid);

        listWarehouseAreDto = new ArrayList<>();
        for (InvWarehouseArea area : listOfwarehouseArea) {
            var areaDto = new InvWarehouseAreaDto(area.getId(), area.getWarehouseCode(), area.getAreaName(), area.getTypeId());
            if (includeStorage) {
                List<InvWarehouseAreaStorage> storages = warehouseService.getAllStorageByArea(area);
                if (Utilities.isNotBlank(storages)) {
                    List<String> storageTypes = new ArrayList<>();
                    for (InvWarehouseAreaStorage storage : storages) {
                        storageTypes.add(storage.getOssStorageAreaUuid());
                    }

                    areaDto.setOssStorageTypes(storageTypes);
                }
            }
            listWarehouseAreDto.add(areaDto);
        }
        return listWarehouseAreDto;
    }

    public List<InvWarehouseAreaDto> getAllWarehouseArea(boolean includeStorage) {
        List<InvWarehouseAreaDto> listwarehouseAreDto = null;
        List<InvWarehouseArea> listOfwarehouseArea = this.invWarehouseAreaDao.findAll();
        listwarehouseAreDto = new ArrayList<>();
        for (InvWarehouseArea area : listOfwarehouseArea) {
            var areaDto = new InvWarehouseAreaDto(area.getId(), area.getWarehouseCode(), area.getAreaName(), area.getTypeId());
            if (includeStorage) {
                List<InvWarehouseAreaStorage> storages = warehouseService.getAllStorageByArea(area);
                if (Utilities.isNotBlank(storages)) {
                    List<String> storageTypes = new ArrayList<>();
                    for (InvWarehouseAreaStorage storage : storages) {
                        storageTypes.add(storage.getOssStorageAreaUuid());
                    }

                    areaDto.setOssStorageTypes(storageTypes);
                }
            }
            listwarehouseAreDto.add(areaDto);
        }
        return listwarehouseAreDto;
    }

    public List<InvWarehouseAreaDto> getAllWasteAreaByWarehouse(String warehouseUuid) {
        List<InvWarehouseAreaDto> wasteAreaDtos = null;
        List<InvWarehouseArea> wasteAreas = this.invWarehouseAreaDao.findByWarehouseUuidAndTypeId(warehouseUuid, WAREHOUSE_AREA_WASTE_TYPE_ID);

        if (Utilities.isNotBlank(wasteAreas)) {
            wasteAreaDtos = new ArrayList<>();

            for (InvWarehouseArea item : wasteAreas) {
                wasteAreaDtos.add(new InvWarehouseAreaDto(item.getId(), item.getWarehouseCode(), item.getAreaName(), item.getTypeId()));
            }
        }

        return wasteAreaDtos;
    }

    public List<InvWarehouseAreaDto> getProductionAreaByWarehouse(String warehouseUuid) {
        List<InvWarehouseAreaDto> productionAreaDtos = null;
        List<InvWarehouseArea> productionAreas = this.invWarehouseAreaDao.findByWarehouseUuidAndTypeId(warehouseUuid, WAREHOUSE_AREA_PRODUCTION_TYPE_ID);

        if (Utilities.isNotBlank(productionAreas)) {
            productionAreaDtos = new ArrayList<>();

            for (InvWarehouseArea item : productionAreas) {
                productionAreaDtos.add(new InvWarehouseAreaDto(item.getId(), item.getWarehouseCode(), item.getAreaName(), item.getTypeId()));
            }
        }

        return productionAreaDtos;
    }

    public List<InvCodeDescriptionDto> getInvCodeDescriptionByGrade() {
        List<InvCodeDescriptionDto> listCodeDescriptionDto = null;
        List<InvCodeDescription> listOfCodeDescription = this.invCodeDescriptionDao.findAllByType(Constants.CODE_DESCRIPTION_GRADE);

        listCodeDescriptionDto = new ArrayList<>();
        for (InvCodeDescription item : listOfCodeDescription) {
            listCodeDescriptionDto.add(new InvCodeDescriptionDto(item.getTypeKey(), item.getCode(), item.getDescription()));
        }
        logger.debug("code description DTO found : {}", listCodeDescriptionDto.size());
        return listCodeDescriptionDto;
    }

    private String getUomFromSkuId(String skuId) {
        String uom = null;
        try {
            SkuByIdResponse skuSummary = ossService.getSkuForId(skuId);

            if (Utilities.isNotBlank(skuSummary) && Utilities.isNotBlank(skuSummary.getSkuData())) {
                uom = getUomFromPackSizeId(skuSummary.getSkuData().getPackSizeId());
            }
        } catch (Exception e) {
            logger.error("Failed 1 to get SKU UOM.", e);
        }
        return uom;
    }

    private String getUomFromPackSizeId(String packSizeId) {
        String uom = null;
        try {
            var packSizeDto = ossService.getPackSize(packSizeId);
            if (packSizeDto != null) {
                var skuUomsDto = ossService.getUom(packSizeDto.getUomId());
                if (skuUomsDto != null) {
                    uom = skuUomsDto.getCode();
                }
            }
        } catch (Exception e) {
            logger.error("Failed 2 to get SKU UOM.", e);
        }

        return uom;
    }

    private PackSizeDto getPackSizeId(String packSizeId) {
        PackSizeDto packSizeDto = null;
        try {
            packSizeDto = ossService.getPackSize(packSizeId);
        } catch (Exception e) {
            logger.error("Failed 3 to get SKU UOM.", e);
        }

        return packSizeDto;
    }

    public List<SkuSummariesDto> getSkuGradesForRepacking(String skuId) {
        List<SkuGradeDto> skuGrades;
        List<InvCodeDescription> gradeWasteCodeDesriptions = this.invCodeDescriptionDao.findGradeWaste();
        logger.info("grd codeWastDescriptions size:{}", gradeWasteCodeDesriptions.size());
        List<SkuSummariesDto> skuSummaries = new ArrayList<>();
        SkuGradeResponse gradeResponse = ossService.getSkuGrades(skuId);
        logger.info("grd response:{}", gradeResponse);
        SkuByIdResponse skuResponse = ossService.getSkuForId(skuId);
        logger.info("sku response:{}", skuResponse);

        if (Utilities.isNotBlank(gradeResponse)
                && Utilities.isNotBlank(gradeResponse.getSkuGrades())) {
            skuGrades = gradeResponse.getSkuGrades();
            for (SkuGradeDto sku : skuGrades) {
                logger.info("SkuGradeDto : {}", sku);
                if (Utilities.isNotBlank(sku.getRelationship()) && Utilities.isNotBlank(sku.getRelationship().getRelationshipType())) {
                    if (sku.getRelationship().getRelationshipType().getCode().equals("CHANGE_GRADE")) {
                        String uom = getUomFromSkuId(sku.getSku().getId());
                        SkuSummariesDto skuSummary = sku.getSku();
                        skuSummary.setParentToChildMultiplier(sku.getRelationship().getParentToChildMultiplier());
                        skuSummary.setRelationshipType(sku.getRelationship().getRelationshipType().getCode());
                        skuSummary.setUom(uom);
                        skuSummary.setUomCode(uom);
                        skuSummaries.add(skuSummary);
                    }

                    if (sku.getRelationship().getRelationshipType().getCode().equals("CHANGE_PACKSIZE")) {
                        String uom = getUomFromSkuId(sku.getSku().getId());
                        SkuSummariesDto skuSummary = sku.getSku();
                        skuSummary.setParentToChildMultiplier(sku.getRelationship().getParentToChildMultiplier());
                        skuSummary.setRelationshipType(sku.getRelationship().getRelationshipType().getCode());
                        skuSummary.setUom(uom);
                        skuSummary.setUomCode(uom);
                        skuSummaries.add(skuSummary);
                    }

                }
            }

        }

        if (Utilities.isNotBlank(skuResponse)
                && Utilities.isNotBlank(skuResponse.getSkuData())) {
            SkuSummariesDto sku = skuResponse.getSkuData();
            logger.info("sku : {}", sku);
            if (Utilities.isNotBlank(sku)) {
                var uom = getUomFromPackSizeId(sku.getPackSizeId());
                var newItemSku = new SkuSummariesDto();
                newItemSku.setId(sku.getId());
                newItemSku.setSkuNumber(sku.getSkuNumber());
                newItemSku.setSkuDescription(sku.getSkuDescription());
                newItemSku.setParentToChildMultiplier(1.0);
                newItemSku.setUom(uom);
                newItemSku.setUomCode(uom);
                skuSummaries.add(newItemSku);
            }
        }

        return skuSummaries;
    }

    public List<SkuSummariesForGradeDto> getSkuGrades(String skuId) {
        List<SkuGradeDto> skuGrades;
        List<InvCodeDescription> gradeWasteCodeDesriptions = this.invCodeDescriptionDao.findGradeWaste();
        List<SkuSummariesForGradeDto> skuSummaries = new ArrayList<>();
        SkuGradeResponse gradeResponse = ossService.getSkuGrades(skuId);
        logger.info("grd response:{}", gradeResponse);
        SkuByIdResponse skuResponse = ossService.getSkuForId(skuId);
        logger.info("sku response:{}", skuResponse);
        var skuDto = skuResponse.getSkuData();
        var packSizeDto = ossService.getPackSize(skuDto.getPackSizeId());

        if (Utilities.isNotBlank(gradeResponse) && Utilities.isNotBlank(gradeResponse.getSkuGrades())) {
            skuGrades = gradeResponse.getSkuGrades();

            for (SkuGradeDto sku : skuGrades) {
                String uom = getUomFromSkuId(sku.getSku().getId());
                SkuSummariesForGradeDto skuSummary = sku.getSku();

                var packSize = sku.getSku().getPackSize();
                skuSummary.setParentToChildMultiplier(sku.getRelationship().getParentToChildMultiplier());
                skuSummary.setRelationshipType(sku.getRelationship().getRelationshipType().getCode());
                skuSummary.setUom(uom);
                skuSummary.setUomCode(uom);
                skuSummary.setQtyUos(packSize.getQuantity());
                skuSummary.setPackSize(null);
                skuSummaries.add(skuSummary);
                if (!logger.isDebugEnabled()) {
                    logger.info("SkuSummaries : {}", Utilities.objToJsonString(skuSummaries));
                }
            }

        }

        if (Utilities.isNotBlank(skuResponse)
                && Utilities.isNotBlank(skuResponse.getSkuData())) {
            SkuSummariesDto sku = skuResponse.getSkuData();
            logger.info("sku : {}", sku);
            if (Utilities.isNotBlank(sku)) {
                var uom = getUomFromPackSizeId(sku.getPackSizeId());
                var packSize = getPackSizeId(sku.getPackSizeId());
                var newItemSku = new SkuSummariesForGradeDto();
                newItemSku.setId(sku.getId());
                newItemSku.setSkuNumber(sku.getSkuNumber());
                newItemSku.setSkuDescription(sku.getSkuDescription());
                newItemSku.setParentToChildMultiplier(1.0);
                newItemSku.setUom(uom);
                newItemSku.setUomCode(uom);
                newItemSku.setQtyUos(packSize != null ? packSize.getQuantity() : 0);
                skuSummaries.add(newItemSku);
            }
        }

        for (var itemGrade : gradeWasteCodeDesriptions) {
            var newItemSku = new SkuSummariesForGradeDto();
            newItemSku.setId(itemGrade.getCode());
            newItemSku.setSkuNumber(itemGrade.getCode());
            newItemSku.setSkuDescription(itemGrade.getDescription());
            newItemSku.setParentToChildMultiplier(1.0);
            newItemSku.setQtyUos(packSizeDto.getQuantity());
            skuSummaries.add(newItemSku);
        }

        return skuSummaries;
    }

    public List<SkuSearchDto> searchSkuSummaries(String warehouseId,
                                                 Long areaId,
                                                 String desc,
                                                 List<String> categoryUuids,
                                                 Boolean haveTargetRepack,
                                                 Boolean haveTargetMovement,
                                                 String email,
                                                 String skuBarcode,
                                                 Boolean isActive) {
        long start = new Date().getTime();
        List<SkuSearchDto> listSkuDto = new ArrayList<>();
        var targetDate = determineTargetDate();
        List<InvUserCategory> categoryUsers = userService.getUserCategories(email);
        if (Boolean.FALSE.equals(categoryUsers.isEmpty())) {
            if (Boolean.TRUE.equals(haveTargetRepack)) {
                List<InvTargetRepack> invTargetRepacks = invTargetRepackDao.findAllByWarehouseAndTargetDate(warehouseId, targetDate);
                logger.info("Target Repacks : {}", Utilities.isNotBlank(invTargetRepacks) ? invTargetRepacks.size() : 0);

                if (Utilities.isNotBlank(invTargetRepacks)) {
                    var isNumber = StringUtils.isNumeric(desc);
                    SkuSummariesDto skuBySkuNumber = null;
                    String skuId = null;
                    if (Boolean.TRUE.equals(isNumber)) {
                        SkuSummariesResponse skuSummariesResponse;
                        if (desc.length() <= 7) {
                            skuSummariesResponse = ossService.getSkuBySkuNumber(desc, isActive);
                        } else {
                            skuSummariesResponse = ossService.getSkuByBarcode(desc, isActive);
                        }

                        var skuList = new ArrayList<>(skuSummariesResponse.getSkuData());
                        if (Utilities.isNotBlank(skuList) && Boolean.FALSE.equals(skuList.isEmpty())) {
                            skuId = skuList.get(0).getId();
                            skuBySkuNumber = skuList.get(0);
                        } else {
                            return new ArrayList<>();
                        }
                    }

                    List<String> skuUuids = new ArrayList<>();
                    for (InvTargetRepack targetRepack : invTargetRepacks) {
                        if (Utilities.isBlank(desc)) {
                            skuUuids.add(targetRepack.getSkuUuid());
                        } else {
                            if (isNumber) {
                                if (targetRepack.getSkuUuid().equals(skuId)) {
                                    skuUuids.add(skuId);
                                    logger.info("sku uuid : {} exist in target repack search by sku number: {}", skuId, desc);
                                }
                            } else {
                                if (targetRepack.getSkuName().toLowerCase().contains(desc.toLowerCase())) {
                                    skuUuids.add(targetRepack.getSkuUuid());
                                }
                            }
                        }
                    }

                    List<SkuSearch> searchSkus = invInventorySummariesDao.searchSkuByWarehouseAndArea(warehouseId, areaId, skuUuids);
                    logger.info("Found target repack {} SKUs for isNumber {}", Utilities.isNotBlank(searchSkus) ? searchSkus.size() : 0, isNumber);

                    Map<String, SkuSummariesDto> skuSummariesMap = new HashMap<>();
                    for (var itemSearch : searchSkus) {
                        String itemSkuId = itemSearch.getUuid().trim();

                        List<String> skuUuidTarget = new ArrayList<>();
                        skuUuidTarget.add(itemSearch.getUuid());

                        SkuSummariesDto skuSummaries = null;
                        if (skuSummariesMap.get(itemSkuId) != null) {
                            skuSummaries = skuSummariesMap.get(itemSkuId);
                        } else {
                            if (isNumber) {
                                skuSummaries = skuBySkuNumber;
                                skuSummariesMap.put(itemSkuId, skuSummaries);
                            } else {
                                var skuByIdResponse = ossService.getSkuForId(itemSkuId);
                                if (skuByIdResponse.getSkuData() != null) {
                                    skuSummaries = skuByIdResponse.getSkuData();
                                    skuSummariesMap.put(itemSkuId, skuSummaries);
                                }
                            }
                        }

                        if (skuSummaries != null) {
                            Double packSize = null;
                            String category = null;

                            // get variant/category
                            if (Boolean.FALSE.equals(categoryUuids.isEmpty())) {
                                var isSameCategory = false;
                                try {
                                    var variantDto = ossService.getVariant(skuSummaries.getVariantId());
                                    if (variantDto != null) {
                                        var categoryDto = ossService.getCategory(variantDto.getCategoryId());
                                        if (Boolean.TRUE.equals(categoryUuids.contains(variantDto.getCategoryId()))) {
                                            isSameCategory = true;
                                        }
                                        if (categoryDto != null) {
                                            category = categoryDto.getName();
                                        }
                                    }
                                } catch (Exception e) {
                                    logger.error(FAILED_GET_SKU_VARIANT, e);
                                }
                                if (category == null || Boolean.FALSE.equals(isSameCategory)) {
                                    continue;
                                }
                            } else {
                                try {
                                    var variantDto = ossService.getVariant(skuSummaries.getVariantId());
                                    if (variantDto != null) {
                                        var categoryDto = ossService.getCategory(variantDto.getCategoryId());
                                        if (categoryDto != null) {
                                            category = categoryDto.getName();
                                        }
                                    }
                                } catch (Exception e) {
                                    logger.error(FAILED_GET_SKU_VARIANT, e);
                                }
                            }

                            // get pack size
                            try {
                                var packSizeDto = ossService.getPackSize(skuSummaries.getPackSizeId());
                                if (packSizeDto != null) {
                                    packSize = packSizeDto.getQuantity();
                                }
                            } catch (Exception e) {
                                logger.error(FAILED_GET_SKU_PACK_SIZE, e);
                            }

                            List<InvTargetRepack> invTargetRepack = getTargetRepacks(warehouseId, targetDate, skuUuidTarget);
                            List<TargetRepackProgressDto> targetRepackProgress = new ArrayList<>();
                            for (InvTargetRepack targetRepack : invTargetRepack) {
                                targetRepackProgress.add(new TargetRepackProgressDto(targetRepack.getTotalPack(), targetRepack.getTargetUom(), targetRepack.getSlot()));
                            }

                            String originalUom = getUomFromPackSizeId(skuSummaries.getPackSizeId());

                            listSkuDto.add(new SkuSearchDto(itemSkuId, skuSummaries.getSkuNumber(), skuSummaries.getSkuDescription(),
                                    warehouseId, itemSearch.getUnitOfMeasures(), originalUom, itemSearch.getTotalWeight(), skuSummaries.getImageMd(),
                                    category, packSize, targetRepackProgress, null, skuSummaries.getIsActive()));
                        } else {
                            logger.info("Target repack SKU not found for uuid '{}'", itemSkuId);
                        }
                    }

                    long end = new Date().getTime();
                    float timeSecs = getElapsedSeconds(start, end);
                    logger.info("Found {} SKUs for target Repack in {} seconds", listSkuDto.size(), timeSecs);
                    return listSkuDto;
                }
            } else if (Boolean.TRUE.equals(haveTargetMovement)) {
                List<InvTargetMovement> invTargetMovements = invTargetMovementDao.findAllByWarehouseAndTargetDate(warehouseId, targetDate);
                logger.info("Target Movement : {}", Utilities.isNotBlank(invTargetMovements) ? invTargetMovements.size() : 0);

                if (Utilities.isNotBlank(invTargetMovements)) {
                    var isNumber = StringUtils.isNumeric(desc);
                    SkuSummariesDto skuBySkuNumber = null;
                    String skuId = null;
                    if (Boolean.TRUE.equals(isNumber)) {
                        SkuSummariesResponse skuSummariesResponse;
                        if (desc.length() <= 7) {
                            skuSummariesResponse = ossService.getSkuBySkuNumber(desc, isActive);
                        } else {
                            skuSummariesResponse = ossService.getSkuByBarcode(desc, isActive);
                        }

                        var skuList = new ArrayList<>(skuSummariesResponse.getSkuData());
                        if (Utilities.isNotBlank(skuList) && Boolean.FALSE.equals(skuList.isEmpty())) {
                            skuId = skuList.get(0).getId();
                            skuBySkuNumber = skuList.get(0);
                        } else {
                            return new ArrayList<>();
                        }
                    }

                    List<String> skuUuids = new ArrayList<>();
                    for (InvTargetMovement targetMovement : invTargetMovements) {
                        if (Utilities.isBlank(desc)) {
                            skuUuids.add(targetMovement.getSkuUuid());
                        } else {
                            if (isNumber) {
                                if (targetMovement.getSkuUuid().equals(skuId)) {
                                    skuUuids.add(skuId);
                                    logger.info("sku uuid : {} exist in target movement search by sku number: {}", skuId, desc);
                                }
                            } else {
                                if (targetMovement.getSkuName().toLowerCase().contains(desc.toLowerCase())
                                        && !skuUuids.contains(targetMovement.getSkuUuid())) {
                                    skuUuids.add(targetMovement.getSkuUuid());
                                }
                            }
                        }
                    }
                    List<SkuSearch> searchSkus = invInventorySummariesDao.searchSkuByWarehouseAndArea(warehouseId, areaId, skuUuids);
                    logger.info("Found target movement {} SKUs for isNumber {}", Utilities.isNotBlank(searchSkus) ? searchSkus.size() : 0, isNumber);

                    Map<String, SkuSummariesDto> skuSummariesMap = new HashMap<>();
                    for (SkuSearch itemSearch : searchSkus) {
                        String itemSkuId = itemSearch.getUuid().trim();

                        List<String> skuUuidTarget = new ArrayList<>();
                        skuUuidTarget.add(itemSearch.getUuid());

                        SkuSummariesDto skuSummaries = null;
                        if (skuSummariesMap.get(itemSkuId) != null) {
                            skuSummaries = skuSummariesMap.get(itemSkuId);
                        } else {
                            if (isNumber) {
                                skuSummaries = skuBySkuNumber;
                                skuSummariesMap.put(itemSkuId, skuSummaries);
                            } else {
                                var skuByIdResponse = ossService.getSkuForId(itemSkuId);
                                if (skuByIdResponse.getSkuData() != null) {
                                    skuSummaries = skuByIdResponse.getSkuData();
                                    skuSummariesMap.put(itemSkuId, skuSummaries);
                                }
                            }
                        }

                        if (skuSummaries != null) {
                            Double packSize = null;
                            String category = null;

                            if (Boolean.FALSE.equals(categoryUuids.isEmpty())) {
                                var isSameCategory = false;
                                try {
                                    var variantDto = ossService.getVariant(skuSummaries.getVariantId());
                                    if (variantDto != null) {
                                        var categoryDto = ossService.getCategory(variantDto.getCategoryId());
                                        if (Boolean.TRUE.equals(categoryUuids.contains(variantDto.getCategoryId()))) {
                                            isSameCategory = true;
                                        }
                                        if (categoryDto != null) {
                                            category = categoryDto.getName();
                                        }
                                    }
                                } catch (Exception e) {
                                    logger.error(FAILED_GET_SKU_VARIANT, e);
                                }
                                if (category == null || Boolean.FALSE.equals(isSameCategory)) {
                                    continue;
                                }
                            } else {
                                try {
                                    var variantDto = ossService.getVariant(skuSummaries.getVariantId());
                                    if (variantDto != null) {
                                        var categoryDto = ossService.getCategory(variantDto.getCategoryId());
                                        if (categoryDto != null) {
                                            category = categoryDto.getName();
                                        }
                                    }
                                } catch (Exception e) {
                                    logger.error(FAILED_GET_SKU_VARIANT, e);
                                }
                            }

                            // get pack size
                            try {
                                var packSizeDto = ossService.getPackSize(skuSummaries.getPackSizeId());
                                if (packSizeDto != null) {
                                    packSize = packSizeDto.getQuantity();
                                }
                            } catch (Exception e) {
                                logger.error(FAILED_GET_SKU_PACK_SIZE, e);
                            }

                            List<InvTargetMovement> invTargetMovement = getTargetMovements(warehouseId, targetDate, skuUuidTarget);
                            List<TargetMovementProgressDto> targetMovementProgress = new ArrayList<>();
                            for (InvTargetMovement targetMovement : invTargetMovement) {
                                targetMovementProgress.add(new TargetMovementProgressDto(targetMovement.getTotalMove(), targetMovement.getTargetUos()));
                            }

                            String originalUom = getUomFromPackSizeId(skuSummaries.getPackSizeId());
                            listSkuDto.add(new SkuSearchDto(itemSkuId, skuSummaries.getSkuNumber(), skuSummaries.getSkuDescription(),
                                    warehouseId, itemSearch.getUnitOfMeasures(), originalUom, itemSearch.getTotalWeight(), skuSummaries.getImageMd(),
                                    category, packSize, null, targetMovementProgress, skuSummaries.getIsActive()));
                        } else {
                            logger.info("Target movement SKU not found for uuid '{}'", itemSkuId);
                        }
                    }

                    long end = new Date().getTime();
                    float timeSecs = getElapsedSeconds(start, end);
                    logger.info("Found {} SKUs for target Movement in {} seconds", listSkuDto.size(), timeSecs);
                    return listSkuDto;
                }
            } else {
                List<SkuSummariesDto> skuList;
                SkuSummariesResponse skuSummariesResponse;

                if (Boolean.FALSE.equals(categoryUuids.isEmpty())) {
                    List<SkuSummariesDto> skuListTemp = new ArrayList<>();
                    for (String categoryUuid : categoryUuids) {
                        if (Utilities.isNotBlank(skuBarcode)) {
                            skuSummariesResponse = ossService.getSkuByBarcode(skuBarcode, isActive);
                        } else {
                            if (!StringUtils.isNumeric(desc)) {
                                skuSummariesResponse = ossService.getSkuByDescriptionWithLimit(desc, categoryUuid, DEFAULT_SKU_LIMIT_SEARCH, isActive);
                            } else {
                                if (desc.length() <= 7) {
                                    skuSummariesResponse = ossService.getSkuBySkuNumber(desc, isActive);
                                } else {
                                    skuSummariesResponse = ossService.getSkuByBarcode(desc, isActive);
                                }
                            }
                        }
                        if (Utilities.isNotBlank(skuListTemp)) {
                            skuListTemp.addAll(new ArrayList<>(skuSummariesResponse.getSkuData()));
                        } else {
                            skuListTemp = new ArrayList<>(skuSummariesResponse.getSkuData());
                        }
                    }
                    skuList = new ArrayList<>(new HashSet<>(skuListTemp));
                } else {
                    List<CategoryDto> listCategories = ossService.getCategoryList();
                    if (listCategories.size() == categoryUsers.size()) {
                        if (Utilities.isNotBlank(skuBarcode)) {
                            skuSummariesResponse = ossService.getSkuByBarcode(skuBarcode, isActive);
                        } else {
                            if (!StringUtils.isNumeric(desc)) {
                                skuSummariesResponse = ossService.getSkuByDescriptionWithLimit(desc, DEFAULT_SKU_LIMIT_SEARCH, isActive);
                            } else {
                                if (desc.length() <= 7) {
                                    skuSummariesResponse = ossService.getSkuBySkuNumber(desc, isActive);
                                } else {
                                    skuSummariesResponse = ossService.getSkuByBarcode(desc, isActive);
                                }
                            }
                        }
                        skuList = new ArrayList<>(skuSummariesResponse.getSkuData());
                    } else {
                        List<SkuSummariesDto> skuListTemp = new ArrayList<>();
                        for (InvUserCategory categoryUser : categoryUsers) {
                            if (Utilities.isNotBlank(skuBarcode)) {
                                skuSummariesResponse = ossService.getSkuByBarcode(skuBarcode, isActive);
                            } else {
                                if (!StringUtils.isNumeric(desc)) {
                                    skuSummariesResponse = ossService.getSkuByDescriptionWithLimit(desc, categoryUser.getCategoryUuid(), DEFAULT_SKU_LIMIT_SEARCH, isActive);
                                } else {
                                    if (desc.length() <= 7) {
                                        skuSummariesResponse = ossService.getSkuBySkuNumber(desc, isActive);
                                    } else {
                                        skuSummariesResponse = ossService.getSkuByBarcode(desc, isActive);
                                    }
                                }
                            }
                            if (Utilities.isNotBlank(skuListTemp)) {
                                skuListTemp.addAll(new ArrayList<>(skuSummariesResponse.getSkuData()));
                            } else {
                                skuListTemp = new ArrayList<>(skuSummariesResponse.getSkuData());
                            }
                        }
                        skuList = new ArrayList<>(new HashSet<>(skuListTemp));
                    }
                }

                if (Utilities.isNotBlank(skuList)) {
                    List<String> skuUuidSummaries = new ArrayList<>();

                    for (SkuSummariesDto itemStock : skuList) {
                        skuUuidSummaries.add(itemStock.getId());
                    }

                    List<SkuSearch> skuSearchs = invInventorySummariesDao.searchSkuByWarehouseAndArea(warehouseId, areaId, skuUuidSummaries);

                    for (SkuSearch itemSearch : skuSearchs) {
                        String itemSkuid = itemSearch.getUuid().trim();
                        for (SkuSummariesDto skuSummaries : skuList) {
                            if (skuSummaries.getId().equals(itemSkuid)) {
                                Double packSize = null;
                                String category = null;

                                // get variant/category
                                try {
                                    var variantDto = ossService.getVariant(skuSummaries.getVariantId());
                                    if (variantDto != null) {
                                        var categoryDto = ossService.getCategory(variantDto.getCategoryId());

                                        if (categoryDto != null) {
                                            category = categoryDto.getName();
                                        }
                                    }
                                } catch (Exception e) {
                                    logger.error(FAILED_GET_SKU_VARIANT, e);
                                }

                                // get pack size
                                try {
                                    var packSizeDto = ossService.getPackSize(skuSummaries.getPackSizeId());

                                    if (packSizeDto != null) {
                                        packSize = packSizeDto.getQuantity();
                                    }
                                } catch (Exception e) {
                                    logger.error(FAILED_GET_SKU_PACK_SIZE, e);
                                }

                                String originalUom = getUomFromPackSizeId(skuSummaries.getPackSizeId());
                                listSkuDto.add(new SkuSearchDto(itemSkuid, skuSummaries.getSkuNumber(), skuSummaries.getSkuDescription(),
                                        warehouseId, itemSearch.getUnitOfMeasures(), originalUom, itemSearch.getTotalWeight(), skuSummaries.getImageMd(),
                                        category, packSize, skuSummaries.getIsActive()));
                            }
                        }
                    }
                    long end = new Date().getTime();
                    float timeSecs = getElapsedSeconds(start, end);
                    logger.info("Found {} SKUs in {} seconds", listSkuDto.size(), timeSecs);
                    return listSkuDto;
                }
            }
        }
        return listSkuDto;
    }

    public List<PoItem> searchSkuSummariesByBarcode(String warehouseId,
                                                    Long areaId,
                                                    String email,
                                                    String skuBarcode) {

        SkuSummariesResponse skuSummariesResponse;
        skuSummariesResponse = ossService.getSkuByBarcode(skuBarcode, null);

        if (Utilities.isNotBlank(skuSummariesResponse.getSkuData())) {
            List<String> skuUuidSummaries = new ArrayList<>();

            for (SkuSummariesDto itemStock : skuSummariesResponse.getSkuData()) {
                skuUuidSummaries.add(itemStock.getId());
            }

            logger.info("list sku uuid : {}", skuUuidSummaries);
            List<SkuSearch> skuSearches = invInventorySummariesDao.searchSkuByWarehouseAndArea(warehouseId, areaId, skuUuidSummaries);
            if (Utilities.isNotBlank(skuSearches)) {
                logger.info("list sku Summaries : {}", skuSearches);

                List<PoItem> poItems = new ArrayList<>();
                for (SkuSearch skuSearch : skuSearches) {
                    List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.getPoBySkuId(warehouseId, areaId, skuSearch.getUuid());

                    if (Utilities.isNotBlank(listPoBySkuId)) {
                        Map<String, SkuSummariesDto> skuCacheMap = new HashMap<>();
                        for (PoBySkuId item : listPoBySkuId) {
                            String skuNumber = null;
                            String skuName = null;
                            String photo = null;
                            String category = null;
                            if (skuCacheMap.get(item.getSkuUuid()) != null) {
                                skuNumber = skuCacheMap.get(item.getSkuUuid()).getSkuNumber();
                                skuName = skuCacheMap.get(item.getSkuUuid()).getSkuDescription();
                                photo = skuCacheMap.get(item.getSkuUuid()).getImageMd();
                                category = ossService.getCategoryFromVariantId(skuCacheMap.get(item.getSkuUuid()).getVariantId());
                            } else {
                                var skuByIdResponse = ossService.getSkuForId(item.getSkuUuid());
                                if (skuByIdResponse != null && skuByIdResponse.getSkuData() != null) {
                                    skuNumber = skuByIdResponse.getSkuData().getSkuNumber();
                                    skuName = skuByIdResponse.getSkuData().getSkuDescription();
                                    photo = skuByIdResponse.getSkuData().getImageMd();
                                    category = ossService.getCategoryFromVariantId(skuByIdResponse.getSkuData().getVariantId());
                                    skuCacheMap.put(item.getSkuUuid(), skuByIdResponse.getSkuData());
                                } else {
                                    logger.info("No SKU data found for skuUuid: {}", item.getSkuUuid());
                                }
                            }

                            poItems.add(new PoItem(item.getWmsPoSkuCode(), item.getSkuUuid(), skuNumber, skuName,
                                    item.getInboundDate().getTime(), item.getInitialWeight(), item.getUom(), item.getExpiryDate() != null ? item.getExpiryDate().getTime() : null,
                                    item.getSupplierId(), item.getSupplierName(), item.getCodeGrade(), item.getInboundQty(), photo, category));
                        }
                    }
                }
                logger.debug("poItems : {}", poItems);
                return poItems;

            }
        }

        return Collections.emptyList();
    }

    public Date determineTargetDate() {
        var createdDate = Utilities.getCurrentDateTime();

        Date todayAtCutOffHour = Utilities.getTodayAt(propertyConfig.getRepackCutOffHour());

        if (createdDate.before(todayAtCutOffHour)) {
            return Utilities.getTodayDate();
        } else {
            return Utilities.getTomorrowDate();
        }
    }

    public List<InvTargetRepack> getTargetRepacks(String warehouse, Date targetDate, List<String> skuUuids) {
        return invTargetRepackDao.findAllByWarehouseAndTargetDateAndSkuUuidIn(warehouse, targetDate, skuUuids);
    }

    public List<InvTargetMovement> getTargetMovements(String warehouse, Date targetDate, List<String> skuUuid) {
        return invTargetMovementDao.findAllByWarehouseAndTargetDateAndSkuUuidIn(warehouse, targetDate, skuUuid);
    }

    public List<SkuSearchDto> searchWasteSkuSummaries(String warehouseId, Long areaId, String desc, List<String> categoryUuids, Boolean haveTargetRepack, Boolean haveTargetMovement,
                                                      String email, String skuBarcode, Boolean isActive) {
        List<SkuSummariesDto> skuList;
        SkuSummariesResponse skuSummariesResponse;

        String userEmail = ThreadContext.get(USER_EMAIL);
        List<InvUserCategory> categoryUsers = userService.getUserCategories(userEmail);

        //need revamp
        if (Boolean.FALSE.equals(categoryUsers.isEmpty())) {
            if (Boolean.FALSE.equals(categoryUuids.isEmpty())) {
                List<SkuSummariesDto> skuListTemp = new ArrayList<>();
                for (String categoryUuid : categoryUuids) {
                    if (Utilities.isNotBlank(skuBarcode)) {
                        skuSummariesResponse = ossService.getSkuByBarcode(skuBarcode, isActive);
                    } else {
                        if (!StringUtils.isNumeric(desc)) {
                            skuSummariesResponse = ossService.getSkuByDescriptionWithLimit(desc, categoryUuid, DEFAULT_SKU_LIMIT_SEARCH, isActive);
                        } else {
                            if (desc.length() <= 7) {
                                skuSummariesResponse = ossService.getSkuBySkuNumber(desc, isActive);
                            } else {
                                skuSummariesResponse = ossService.getSkuByBarcode(desc, isActive);
                            }
                        }
                    }
                    if (Utilities.isNotBlank(skuListTemp)) {
                        skuListTemp.addAll(new ArrayList<>(skuSummariesResponse.getSkuData()));
                    } else {
                        skuListTemp = new ArrayList<>(skuSummariesResponse.getSkuData());
                    }
                }
                skuList = new ArrayList<>(new HashSet<>(skuListTemp));
            } else {
                List<CategoryDto> listCategories = ossService.getCategoryList();
                if (listCategories.size() == categoryUsers.size()) {
                    if (Utilities.isNotBlank(skuBarcode)) {
                        skuSummariesResponse = ossService.getSkuByBarcode(skuBarcode, isActive);
                    } else {
                        if (!StringUtils.isNumeric(desc)) {
                            skuSummariesResponse = ossService.getSkuByDescriptionWithLimit(desc, DEFAULT_SKU_LIMIT_SEARCH, isActive);
                        } else {
                            if (desc.length() <= 7) {
                                skuSummariesResponse = ossService.getSkuBySkuNumber(desc, isActive);
                            } else {
                                skuSummariesResponse = ossService.getSkuByBarcode(desc, isActive);
                            }
                        }
                    }
                    skuList = new ArrayList<>(skuSummariesResponse.getSkuData());
                } else {
                    List<SkuSummariesDto> skuListTemp = new ArrayList<>();
                    for (InvUserCategory categoryUser : categoryUsers) {
                        if (Utilities.isNotBlank(skuBarcode)) {
                            skuSummariesResponse = ossService.getSkuByBarcode(skuBarcode, isActive);
                        } else {
                            if (!StringUtils.isNumeric(desc)) {
                                skuSummariesResponse = ossService.getSkuByDescriptionWithLimit(desc, categoryUser.getCategoryUuid(), DEFAULT_SKU_LIMIT_SEARCH, isActive);
                            } else {
                                if (desc.length() <= 7) {
                                    skuSummariesResponse = ossService.getSkuBySkuNumber(desc, isActive);
                                } else {
                                    skuSummariesResponse = ossService.getSkuByBarcode(desc, isActive);
                                }
                            }
                        }
                        if (Utilities.isNotBlank(skuListTemp)) {
                            skuListTemp.addAll(new ArrayList<>(skuSummariesResponse.getSkuData()));
                        } else {
                            skuListTemp = new ArrayList<>(skuSummariesResponse.getSkuData());
                        }
                    }
                    skuList = new ArrayList<>(new HashSet<>(skuListTemp));
                }
            }

            if (Utilities.isNotBlank(skuList)) {
                List<String> skuUuidSummaries = new ArrayList<>();

                for (SkuSummariesDto itemStock : skuList) {
                    skuUuidSummaries.add(itemStock.getId());
                }

                List<SkuSearch> skuSearches = invInventorySummariesDao.searchSkuByWarehouseAndAreaAndCodeGrades(warehouseId, areaId, skuUuidSummaries, Arrays.asList(CODE_GRADE_SEMI_WASTE, CODE_GRADE_WASTE));

                List<SkuSearchDto> listSkuDto = new ArrayList<>();
                for (SkuSearch itemSearch : skuSearches) {
                    String itemSkuId = itemSearch.getUuid().trim();

                    for (SkuSummariesDto skuSummaries : skuList) {
                        if (skuSummaries.getId().equals(itemSkuId)) {
                            var originalUom = getUomFromSkuId(itemSkuId);
                            var targetDate = determineTargetDate();
                            List<String> skuUuids = new ArrayList<>();
                            skuUuids.add(itemSkuId);

                            if (Boolean.TRUE.equals(haveTargetRepack)) {
                                List<InvTargetRepack> invTargetRepacks = getTargetRepacks(warehouseId, targetDate, skuUuids);
                                if (Boolean.FALSE.equals(invTargetRepacks.isEmpty())) {
                                    List<TargetRepackProgressDto> invTargetRepackProgress = new ArrayList<>();
                                    for (InvTargetRepack targetRepack : invTargetRepacks) {
                                        invTargetRepackProgress.add(new TargetRepackProgressDto(targetRepack.getTotalPack(), targetRepack.getTargetUom(), targetRepack.getSlot()));
                                    }
                                    listSkuDto.add(new SkuSearchDto(itemSkuId, skuSummaries.getSkuNumber(), skuSummaries.getSkuDescription(),
                                            warehouseId, itemSearch.getUnitOfMeasures(), originalUom, itemSearch.getTotalWeight(), skuSummaries.getImageMd(),
                                            invTargetRepackProgress, null, skuSummaries.getIsActive()));
                                }
                            } else if (Boolean.TRUE.equals(haveTargetMovement)) {
                                List<InvTargetMovement> invTargetMovement = getTargetMovements(warehouseId, targetDate, skuUuids);
                                if (Boolean.FALSE.equals(invTargetMovement.isEmpty())) {
                                    List<TargetMovementProgressDto> invTargetMovementProgress = new ArrayList<>();
                                    for (InvTargetMovement targetMovement : invTargetMovement) {
                                        invTargetMovementProgress.add(new TargetMovementProgressDto(targetMovement.getTotalMove(), targetMovement.getTargetUos()));
                                    }
                                    listSkuDto.add(new SkuSearchDto(itemSkuId, skuSummaries.getSkuNumber(), skuSummaries.getSkuDescription(),
                                            warehouseId, itemSearch.getUnitOfMeasures(), originalUom, itemSearch.getTotalWeight(), skuSummaries.getImageMd(),
                                            null, invTargetMovementProgress, skuSummaries.getIsActive()));
                                }
                            } else {
                                listSkuDto.add(new SkuSearchDto(itemSkuId, skuSummaries.getSkuNumber(), skuSummaries.getSkuDescription(), warehouseId, itemSearch.getUnitOfMeasures(), originalUom, itemSearch.getTotalWeight(), skuSummaries.getImageMd(), skuSummaries.getIsActive()));
                            }
                        }
                    }
                }
                return listSkuDto;
            }
        }
        return Collections.emptyList();
    }

    @Transactional
    public InvInventorySummaries saveInventoryHistoryAndSummaries(InvInventoryHistoryDto historyDto, InvInventorySummariesDto summariesDto, InvWarehouseArea area) {
        var summaries = invInventorySummariesDao.get(summariesDto.getWmsPoSkuCode(),
                summariesDto.getWarehouse(), area, summariesDto.getSkuUuid(), summariesDto.getCodeGrade(),
                summariesDto.getExpiryDate());
        logger.info("InvInventorySummaries : {}", summaries);

        Double previousQtyAreaDestination;
        Double afterQtyAreaDestination;
        if (summaries == null) {
            logger.info("Attempt to insert inventory summaries for poSkuCode '{}'", summariesDto.getWmsPoSkuCode());
            previousQtyAreaDestination = 0D;
            afterQtyAreaDestination = summariesDto.getQty();

            summaries = saveInventorySummaries(summariesDto);
        } else {
            logger.info("Attempt to update inventory summaries for poSkuCode '{}'", summariesDto.getWmsPoSkuCode());
            previousQtyAreaDestination = summaries.getQty();
            logger.info("previousQtyAreaDestination '{}'", previousQtyAreaDestination);
            afterQtyAreaDestination = summaries.getQty() + summariesDto.getQty();
            logger.info("afterQtyAreaDestination '{}'", afterQtyAreaDestination);

            summaries.setPhotos(summariesDto.getPhotos());
            summaries.setQty(summaries.getQty() + summariesDto.getQty());
            summaries.setSupplierUuid(summariesDto.getSupplierUuid());
            summaries.setSupplierName(summariesDto.getSupplierName());
            summaries.setUom(summariesDto.getUom());
            invInventorySummariesDao.save(summaries);
        }

        InvInventoryHistory history = saveInventoryHistory(historyDto);

        // save stock balance
        stockBalanceService.save(history, null, summaries, null, null,
                previousQtyAreaDestination, afterQtyAreaDestination, CODE_TRANSACTION_INBOUND, null);

        return summaries;
    }

    public InvInventoryHistory saveInventoryHistory(InvInventoryHistoryDto dto) {
        InvInventoryHistory history = dto.toDomain();
        invInventoryHistoryDao.save(history);
        return history;
    }

    public void saveInventoryHistory(List<InvInventoryHistoryDto> historyDtos) {
        List<InvInventoryHistory> histories = historyDtos.stream().map(InvInventoryHistoryDto::toDomain).collect(Collectors.toList());
        invInventoryHistoryDao.saveAll(histories);
    }

    public InvInventorySummaries saveInventorySummaries(InvInventorySummariesDto dto) {
        InvInventorySummaries summaries = dto.toDomain();
        invInventorySummariesDao.save(summaries);
        dto.setId(summaries.getId());
        return summaries;
    }

    public List<InvInventorySummaries> saveInventorySummaries(List<InvInventorySummariesDto> summariesDtos) {
        List<InvInventorySummaries> listInvSummaries = new ArrayList<>();

        for (InvInventorySummariesDto summariesDto : summariesDtos) {
            var area = invWarehouseAreaDao.get(summariesDto.getArea());
            var summaries = invInventorySummariesDao.get(summariesDto.getWmsPoSkuCode(),
                    summariesDto.getWarehouse(), area, summariesDto.getSkuUuid(), summariesDto.getCodeGrade(),
                    summariesDto.getExpiryDate());
            logger.info("InvInventorySummaries : {}", summaries);

            if (summaries == null) {
                logger.info("Attempt to insert inventory summaries for poSkuCode '{}'", summariesDto.getWmsPoSkuCode());
                var result = saveInventorySummaries(summariesDto);
                listInvSummaries.add(result);
            } else {
                logger.info("Attempt to update inventory summaries for poSkuCode '{}'", summariesDto.getWmsPoSkuCode());
                summaries.setPhotos(summariesDto.getPhotos());
                summaries.setQty(summaries.getQty() + summariesDto.getQty());
                summaries.setSupplierUuid(summariesDto.getSupplierUuid());
                summaries.setSupplierName(summariesDto.getSupplierName());
                summaries.setUom(summariesDto.getUom());
               var invSummaries = invInventorySummariesDao.save(summaries);
                listInvSummaries.add(invSummaries);
            }
        }
        return listInvSummaries;
    }

    public List<Integer> getRipenessLevel() {
        var ripenessLevelResponse = ossService.getRipenessLevel();
        return ripenessLevelResponse.getRipeness();
    }

    public List<InvCodeDescriptionDto> getCodeDescription(String type) {
        List<InvCodeDescription> listCodeDescription = invCodeDescriptionDao.findAllByType(type);
        List<InvCodeDescriptionDto> listDto = new ArrayList<>();
        for (InvCodeDescription invCodeDescription : listCodeDescription) {
            listDto.add(new InvCodeDescriptionDto(invCodeDescription.getTypeKey(), invCodeDescription.getCode(), invCodeDescription.getDescription()));
        }
        return listDto;
    }

    public InvStagingJob saveStagingJobs(JobSheetDto jobPost, Integer status, String email, String codeTransaction) {
        var stagingJob = new InvStagingJob();
        if (jobPost.getId() != null && jobPost.getId() > 0) {
            stagingJob = invStagingJobDao.get(jobPost.getId());
            stagingJob.setStatus(status);
            stagingJob.setUpdatedAt(Utilities.getCurrentDateTime());
            stagingJob.setUpdatedBy(email);
            logger.info("stagingJob exist: {}", stagingJob);
        } else {
            logger.info("stagingJob areaSource: {}", jobPost.getAreaSource());
            var areaSource = invWarehouseAreaDao.get(jobPost.getAreaSource());
            logger.info("result stagingJob areaSource: {}", areaSource);
            InvWarehouseArea areaDestination = (Utilities.isNotBlank(jobPost.getAreaDestination()) && jobPost.getAreaDestination() > 0) ? invWarehouseAreaDao.get(jobPost.getAreaDestination()) : null;
            logger.info("result stagingJob areaDestination: {}", areaDestination);

            stagingJob.setCreatedAt(Utilities.getCurrentDateTime());
            stagingJob.setCreatedBy(email);
            stagingJob.setCodeTransaction(codeTransaction);
            stagingJob.setWarehouseSource(jobPost.getWarehouseSource());
            stagingJob.setWarehouseDestination(jobPost.getWarehouseDestination());
            stagingJob.setAreaSource(areaSource);
            stagingJob.setAreaDestination(areaDestination);
            stagingJob.setStatus(status);
        }
        stagingJob = invStagingJobDao.save(stagingJob);
        logger.info("save staging job : {}", stagingJob);
        return stagingJob;
    }

    private JobSheetDto insertStaging(JobSheetDto jobPost, Integer status, String email, String codeTransaction) {
        List<InvStaging> listStaging = new ArrayList<>();
        List<PoSkuDto> listPoSku = jobPost.getList();
        if (Utilities.isNotBlank(listPoSku) && Boolean.FALSE.equals(listPoSku.isEmpty())) {
            for (PoSkuDto itemPoSku : listPoSku) {
                String skuUuid = itemPoSku.getSkuUuid();
                Integer skuNumber = Utilities.isBlank(itemPoSku.getSkuNumber()) ? null : itemPoSku.getSkuNumber();
                String skuName = Utilities.isBlank(itemPoSku.getSkuName()) ? null : itemPoSku.getSkuName();
                String uom = itemPoSku.getUnitOfMeassures();
                List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();
                if (Utilities.isNotBlank(listSkuWeight) && Boolean.FALSE.equals(listSkuWeight.isEmpty())) {
                    for (PoInboundWeightDto skuWeight : listSkuWeight) {
                        String poSkuCode = skuWeight.getWmsPoSkuCode();
                        if (Utilities.isNotBlank(poSkuCode) && Utilities.isNotBlank(skuUuid)) {
                            Long expiryDateOri = skuWeight.getExpiryDate();
                            Long inboundDate = skuWeight.getInboundDate();
                            String supplierUuid = skuWeight.getSupplierId();
                            String supplierName = skuWeight.getSupplierName();
                            Boolean isEdit = !Utilities.isBlank(skuWeight.getEdit()) && skuWeight.getEdit();

                            List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
                            if (Utilities.isNotBlank(listSkuItem) && Boolean.FALSE.equals(listSkuItem.isEmpty())) {
                                for (PoItemWeightDto skuItemWeight : listSkuItem) {
                                    String codeGrade = determineCodeGrade(skuItemWeight, skuUuid, jobPost.getAreaDestination());
                                    int ripenessLevel = 0;
                                    if (codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
                                        ripenessLevel = 0;
                                    } else {
                                        if (Utilities.isNotBlank(skuItemWeight.getRipeness())
                                                && skuItemWeight.getRipeness().getValue() != null) {
                                            ripenessLevel = Integer.parseInt(skuItemWeight.getRipeness().getValue());
                                        }
                                    }

                                    Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? 0D : skuItemWeight.getQty();
                                    String codeOutbound;
                                    if (Utilities.isBlank(skuItemWeight.getCodeOutbound()))
                                        codeOutbound = null;
                                    else
                                        codeOutbound = (Utilities.isBlank(skuItemWeight.getCodeOutbound().getValue()) ? null : skuItemWeight.getCodeOutbound().getValue());

                                    Integer pack = Utilities.isBlank(skuItemWeight.getPack()) ? 0 : skuItemWeight.getPack();

                                    String reason;
                                    if (Utilities.isBlank(skuItemWeight.getReason()))
                                        reason = null;
                                    else
                                        reason = (Utilities.isBlank(skuItemWeight.getReason().getValue()) ? null : skuItemWeight.getReason().getValue());

                                    String codeInbound;
                                    if (Utilities.isBlank(skuItemWeight.getCodeInbound()))
                                        codeInbound = null;
                                    else
                                        codeInbound = (Utilities.isBlank(skuItemWeight.getCodeInbound().getValue()) ? null : skuItemWeight.getCodeInbound().getValue());

                                    String uploadPhotos = Utilities.isBlank(skuItemWeight.getUploadPhoto()) ? null : skuItemWeight.getUploadPhoto();

                                    String wasteType;
                                    if (Utilities.isBlank(skuItemWeight.getWasteType()))
                                        wasteType = null;
                                    else
                                        wasteType = (Utilities.isBlank(skuItemWeight.getWasteType().getValue()) ? null : skuItemWeight.getWasteType().getValue());

                                    Long expiryDate = skuItemWeight.getExpiryDate() != null ? skuItemWeight.getExpiryDate() : expiryDateOri;
                                    Double qtyUos = Utilities.isBlank(skuItemWeight.getQtyUos()) ? 0D : skuItemWeight.getQtyUos();
                                    Double qtyPackSize = Utilities.isBlank(skuItemWeight.getQtyPackSize()) ? 0D : skuItemWeight.getQtyPackSize();

                                    var invStaging = new InvStaging();
                                    invStaging.setCreatedAt(Utilities.getCurrentDateTime());
                                    invStaging.setCodeGrade(codeGrade);
                                    invStaging.setExpiryDate(expiryDate != null ? new Date(expiryDate) : null);
                                    invStaging.setInboundDate(inboundDate != null ? new Date(inboundDate) : null);
                                    invStaging.setQty(qty);
                                    invStaging.setRipenessLevel(ripenessLevel);
                                    invStaging.setSkuUuid(skuUuid);
                                    invStaging.setSupplierUuid(supplierUuid);
                                    invStaging.setSupplierName(supplierName);
                                    invStaging.setUom(Utilities.isNotBlank(skuItemWeight.getUom()) ? skuItemWeight.getUom() : uom);
                                    invStaging.setWmsPoSkuCode(poSkuCode);
                                    invStaging.setCodeOutbound(codeOutbound);
                                    invStaging.setCodeInbound(codeInbound);
                                    invStaging.setPack(pack);
                                    invStaging.setNote(skuItemWeight.getNote());
                                    invStaging.setReason(reason);
                                    invStaging.setIsEdited(isEdit);
                                    invStaging.setSkuNumber(skuNumber);
                                    invStaging.setSkuName(skuName);
                                    invStaging.setCreatedBy(email);
                                    invStaging.setPhotos(itemPoSku.getPhoto());
                                    invStaging.setUploadPhotos(uploadPhotos);
                                    invStaging.setWasteType(wasteType);
                                    invStaging.setQtyUos(qtyUos);
                                    invStaging.setQtyPackSize(qtyPackSize);
                                    if (codeTransaction.equals(CODE_TRANSACTION_REPACK)) {
                                        invStaging.setIsUnpack(true);
                                    }
                                    listStaging.add(invStaging);
                                }
                            } else {
                                if (status == 0) {   //save status
                                    var invStaging = new InvStaging();
                                    invStaging.setCreatedAt(Utilities.getCurrentDateTime());
                                    invStaging.setExpiryDate(expiryDateOri != null ? new Date(expiryDateOri) : null);
                                    invStaging.setInboundDate(inboundDate != null ? new Date(inboundDate) : null);
                                    invStaging.setCodeGrade(null);
                                    invStaging.setRipenessLevel(null);
                                    invStaging.setQty(0D);
                                    invStaging.setSkuUuid(skuUuid);
                                    invStaging.setSupplierUuid(supplierUuid);
                                    invStaging.setSupplierName(supplierName);
                                    invStaging.setWmsPoSkuCode(poSkuCode);
                                    invStaging.setSkuNumber(skuNumber);
                                    invStaging.setSkuName(skuName);
                                    invStaging.setCreatedBy(email);
                                    invStaging.setPhotos(itemPoSku.getPhoto());
                                    listStaging.add(invStaging);
                                }
                            }
                        }
                    }

                }
            }
        }
        List<InvStaging> newListStaging = new ArrayList<>();
        if (Boolean.FALSE.equals(listStaging.isEmpty())) {
            InvStagingJob objStagingJob = this.saveStagingJobs(jobPost, status, email, codeTransaction);

            for (InvStaging invStaging : listStaging) {
                invStaging.setInvStagingJob(objStagingJob);
                newListStaging.add(invStaging);
            }

            invStagingDao.saveList(newListStaging);
            jobPost.setId(objStagingJob.getId());
        }
        return jobPost;
    }

    public JobSheetDto saveStaging(JobSheetDto jobPost, Integer status, String email, String codeTransaction) {
        if (jobPost.getId() != null && jobPost.getId() > 0) {
            var stagingJob = invStagingJobDao.get(jobPost.getId());

            if (Utilities.isBlank(stagingJob)) {
                logger.info("staging job with id-{}, not exist", jobPost.getId());
                return null;
            }

            if (stagingJob.getStatus() == 0) {
                List<InvStaging> listStaging = invStagingDao.getDetailsByJob(stagingJob);
                if (Utilities.isNotBlank(listStaging)) {
                    invStagingDao.deleteAll(listStaging);
                }
                return insertStaging(jobPost, status, email, codeTransaction);
            } else {
                jobPost.setJobStatus(stagingJob.getStatus());
            }

            return jobPost;
        } else {
            return insertStaging(jobPost, status, email, codeTransaction);
        }
    }

    public List<JobSheetDto> getUnfinishedEntriesStockTake(String email) {
        Date[] dates = determineStartAndResetTime(propertyConfig.getStockTakeResetHour());
        Date startTime = dates[0];
        Date resetTime = dates[1];

        List<InvStagingJob> jobs = invStagingJobDao.getUnfinishedEntriesStockTake(email, startTime, resetTime);
        return buildUnfinishedEntries(jobs, CODE_TRANSACTION_STOCK_TAKE);
    }

    public List<JobSheetDto> getUnfinishedEntriesOutbound(String email) {
        Date[] dates = determineStartAndResetTime(propertyConfig.getAdditionalOutboundResetHour());
        Date startTime = dates[0];
        Date resetTime = dates[1];

        List<InvStagingJob> jobs = invStagingJobDao.getUnfinishedEntriesOutbound(email, startTime, resetTime);
        return buildUnfinishedEntries(jobs, CODE_TRANSACTION_OUTBOUND);
    }

    public List<JobSheetDto> getUnfinishedEntriesStockTransfer(String email) {
        Date[] dates = determineStartAndResetTime(propertyConfig.getStockTransferResetHour());
        Date startTime = dates[0];
        Date resetTime = dates[1];

        List<InvStagingJob> jobs = invStagingJobDao.getUnfinishedEntriesStockTransfer(email, startTime, resetTime);
        return buildUnfinishedEntries(jobs, CODE_TRANSACTION_STOCK_TRANSFER);
    }

    public List<JobSheetDto> getUnfinishedEntriesStockMovement(String email) {
        Date[] dates = determineStartAndResetTime(propertyConfig.getStockMovementResetHour());
        Date startTime = dates[0];
        Date resetTime = dates[1];

        List<InvStagingJob> jobs = invStagingJobDao.getUnfinishedEntriesStockMovement(email, startTime, resetTime);
        return buildUnfinishedEntries(jobs, CODE_TRANSACTION_STOCK_MOVEMENT);
    }

    public List<JobSheetDto> getUnfinishedEntriesRepack(String email) {
        Date[] dates = determineStartAndResetTime(propertyConfig.getRepackResetHour());
        Date startTime = dates[0];
        Date resetTime = dates[1];

        List<InvStagingJob> jobs = invStagingJobDao.getUnfinishedEntriesRepack(email, startTime, resetTime);
        return buildUnfinishedEntries(jobs, CODE_TRANSACTION_REPACK);
    }

    public List<JobSheetDto> getUnfinishedEntriesWaste(String email) {
        Date[] dates = determineStartAndResetTime(propertyConfig.getWasteResetHour());
        Date startTime = dates[0];
        Date resetTime = dates[1];

        List<InvStagingJob> jobs = invStagingJobDao.getUnfinishedEntriesWaste(email, startTime, resetTime);
        return buildUnfinishedEntries(jobs, CODE_TRANSACTION_WASTE);
    }

    public List<JobSheetDto> getUnfinishedEntriesInbound(String email) {
        Date[] dates = determineStartAndResetTime(propertyConfig.getAdditionalInboundResetHour());
        Date startTime = dates[0];
        Date resetTime = dates[1];

        List<InvStagingJob> jobs = invStagingJobDao.getUnfinishedEntriesInbound(email, startTime, resetTime);
        return buildUnfinishedEntries(jobs, CODE_TRANSACTION_INBOUND);
    }

    public InvStagingJob getJob(Long id, String codeTransaction) {
        return invStagingJobDao.get(id, codeTransaction);
    }

    public List<InvStaging> getStagingsByJob(InvStagingJob job) {
        return invStagingDao.getDetailsByJob(job);
    }

    private Date[] determineStartAndResetTime(Integer resetHour) {
        var nowTime = Utilities.getCurrentDateTime();
        Date startTime = Utilities.getStartOfDay(nowTime);
        Date resetTime = Utilities.getTodayAt(resetHour);

        if (resetTime.before(nowTime)) {
            startTime = resetTime;
            resetTime = Utilities.getTomorrowAt(resetHour);
        }

        return new Date[]{startTime, resetTime};
    }

    private List<JobSheetDto> buildUnfinishedEntries(List<InvStagingJob> jobs, String codeTransaction) {
        List<JobSheetDto> dtos = new ArrayList<>();

        if (Utilities.isNotBlank(jobs)) {
            for (InvStagingJob job : jobs) {
                var dto = new JobSheetDto();
                dto.setId(job.getId());
                dto.setCreatedAt(job.getCreatedAt());
                dto.setWarehouseSource(job.getWarehouseSource());
                dto.setWarehouseDestination(job.getWarehouseDestination());
                dto.setAreaSource(Utilities.isNotBlank(job.getAreaSource()) ? job.getAreaSource().getId() : null);
                dto.setAreaDestination(Utilities.isNotBlank(job.getAreaDestination()) ? job.getAreaDestination().getId() : null);

                if (job.getAreaSource() != null) {
                    dto.setAreaName(job.getAreaSource().getAreaName());
                } else {
                    dto.setAreaName(job.getAreaDestination() != null ? job.getAreaDestination().getAreaName() : null);
                }

                List<InvStaging> details = invStagingDao.getDetailsByJob(job);

                if (Utilities.isNotBlank(details)) {
                    Map<String, List<InvStaging>> skuMap = new HashMap<>();
                    for (InvStaging staging : details) {
                        List<InvStaging> stagings = skuMap.get(staging.getSkuUuid());
                        if (Utilities.isNotBlank(stagings)) {
                            stagings.add(staging);
                        } else {
                            stagings = new ArrayList<>();
                            stagings.add(staging);

                            skuMap.put(staging.getSkuUuid(), stagings);
                        }
                    }

                    List<PoSkuDto> poSkuDtos = new ArrayList<>();
                    for (Map.Entry<String, List<InvStaging>> entrySkuMap : skuMap.entrySet()) {
                        String key = entrySkuMap.getKey();
                        List<InvStaging> stagings = skuMap.get(key);

                        Map<String, List<InvStaging>> poSkuCodeMap = new HashMap<>();
                        for (InvStaging staging : stagings) {
                            List<InvStaging> poSkuCodes = poSkuCodeMap.get(staging.getWmsPoSkuCode());
                            if (Utilities.isNotBlank(poSkuCodes)) {
                                poSkuCodes.add(staging);
                            } else {
                                poSkuCodes = new ArrayList<>();
                                poSkuCodes.add(staging);

                                poSkuCodeMap.put(staging.getWmsPoSkuCode(), poSkuCodes);
                            }
                        }

                        List<PoBySkuId> listPoBySkuId = new ArrayList<>();
                        if (codeTransaction.equals(CODE_TRANSACTION_STOCK_TAKE)) {
                            listPoBySkuId = invInventorySummariesDao.findPoBySkuIdStockTake(
                                    job.getWarehouseSource(), Utilities.isNotBlank(job.getAreaDestination()) ? job.getAreaDestination().getId() : null, key);
                        } else if (codeTransaction.equals(CODE_TRANSACTION_REPACK)) {
                            listPoBySkuId = invInventorySummariesDao.findPoBySkuIdRepack(job.getWarehouseSource(), key);
                        } else if (codeTransaction.equals(CODE_TRANSACTION_OUTBOUND)) {
                            listPoBySkuId = invInventorySummariesDao.findPoBySkuIdOutbound(
                                    job.getWarehouseSource(), Utilities.isNotBlank(job.getAreaDestination()) ? job.getAreaDestination().getId() : null, key);
                        } else if (codeTransaction.equals(CODE_TRANSACTION_INBOUND)) {
                            listPoBySkuId = invInventorySummariesDao.findPoBySkuIdInbound(job.getWarehouseSource(), key);
                        } else if (codeTransaction.equals(CODE_TRANSACTION_STOCK_MOVEMENT)) {
                            listPoBySkuId = invInventorySummariesDao.findPoBySkuIdMovement(
                                    job.getWarehouseSource(), Utilities.isNotBlank(job.getAreaDestination()) ? job.getAreaDestination().getId() : null, key);
                        } else if (codeTransaction.equals(CODE_TRANSACTION_WASTE)) {
                            listPoBySkuId = invInventorySummariesDao.findPoBySkuIdWaste(
                                    job.getWarehouseSource(), key);
                        } else if (codeTransaction.equals(CODE_TRANSACTION_STOCK_TRANSFER)) {
                            listPoBySkuId = invInventorySummariesDao.findPoBySkuIdStockTransfer(
                                    job.getWarehouseSource(), job.getAreaSource().getId(), key);
                        }
                        logger.debug("{} listPoBySkuId : {}", codeTransaction, listPoBySkuId);

                        List<PoInboundWeightDto> poList = new ArrayList<>();
                        var poSkuDto = new PoSkuDto();
                        poSkuDto.setSkuUuid(key);
                        poSkuDto.setSkuNumber(stagings.get(0).getSkuNumber());
                        poSkuDto.setSkuName(stagings.get(0).getSkuName());
                        poSkuDto.setWarehouseId(job.getWarehouseSource());
                        poSkuDto.setUnitOfMeassures(stagings.get(0).getUom());
                        poSkuDto.setPhoto(stagings.get(0).getPhotos());

                        List<SkuSearch> skuSearchResult = invInventorySummariesDao.searchSkuByWarehouseAndArea(job.getWarehouseSource(),
                                dto.getAreaSource(), Collections.singletonList(key));
                        logger.info("skuSearchResult : {}", skuSearchResult);
                        if (Utilities.isNotBlank(skuSearchResult)) {
                            poSkuDto.setTotalQty(skuSearchResult.get(0).getTotalWeight()); // TO DO
                        }

                        for (Map.Entry<String, List<InvStaging>> entryPoSkuCodeMap : poSkuCodeMap.entrySet()) {
                            String sKey = entryPoSkuCodeMap.getKey();
                            List<InvStaging> poSkuCodeStgs = poSkuCodeMap.get(sKey);

                            var inboundWeightDto = new PoInboundWeightDto();
                            inboundWeightDto.setExpiryDate(poSkuCodeStgs.get(0).getExpiryDate() != null ? poSkuCodeStgs.get(0).getExpiryDate().getTime() : null);
                            inboundWeightDto.setInboundDate(poSkuCodeStgs.get(0).getInboundDate().getTime());
                            inboundWeightDto.setSupplierId(poSkuCodeStgs.get(0).getSupplierUuid());
                            inboundWeightDto.setSupplierName(poSkuCodeStgs.get(0).getSupplierName());
                            inboundWeightDto.setWmsPoSkuCode(sKey);

                            // set initial weight
                            for (PoBySkuId poBySkuId : listPoBySkuId) {
                                if (poBySkuId.getWmsPoSkuCode().equalsIgnoreCase(sKey)) {
                                    inboundWeightDto.setInitialWeight(poBySkuId.getInitialWeight());
                                    inboundWeightDto.setInboundQty(poBySkuId.getInboundQty());
                                    inboundWeightDto.setCodeGrade(poBySkuId.getCodeGrade());
                                }
                            }

                            List<PoItemWeightDto> itemList = new ArrayList<>();
                            for (InvStaging poSkuCodeStg : poSkuCodeStgs) {
                                if (Utilities.isNotBlank(poSkuCodeStg.getQty()) || Utilities.isNotBlank(poSkuCodeStg.getCodeGrade()) || Utilities.isNotBlank(poSkuCodeStg.getRipenessLevel())) {
                                    var itemWeightDto = new PoItemWeightDto();
                                    itemWeightDto.setQty(poSkuCodeStg.getQty());
                                    if (Utilities.isBlank(poSkuCodeStg.getCodeGrade()) || poSkuCodeStg.getCodeGrade().equals("-")) {
                                        itemWeightDto.setGrade(null);
                                    } else {
                                        itemWeightDto.setGrade(new DropdownValueDto(null, poSkuCodeStg.getCodeGrade()));
                                    }
                                    if (Utilities.isBlank(poSkuCodeStg.getRipenessLevel())) {
                                        itemWeightDto.setRipeness(null);
                                    } else {
                                        itemWeightDto.setRipeness(new DropdownValueDto(null, String.valueOf(poSkuCodeStg.getRipenessLevel())));
                                    }
                                    if (Utilities.isBlank(poSkuCodeStg.getCodeOutbound())) {
                                        itemWeightDto.setCodeOutbound(null);
                                    } else {
                                        itemWeightDto.setCodeOutbound(new DropdownValueDto(null, poSkuCodeStg.getCodeOutbound()));
                                    }
                                    if (Utilities.isBlank(poSkuCodeStg.getCodeInbound())) {
                                        itemWeightDto.setCodeInbound(null);
                                    } else {
                                        itemWeightDto.setCodeInbound(new DropdownValueDto(null, poSkuCodeStg.getCodeInbound()));
                                    }
                                    if (Utilities.isBlank(poSkuCodeStg.getReason())) {
                                        itemWeightDto.setReason(null);
                                    } else {
                                        itemWeightDto.setReason(new DropdownValueDto(null, poSkuCodeStg.getReason()));
                                    }

                                    itemWeightDto.setPack(poSkuCodeStg.getPack());
                                    itemWeightDto.setNote(poSkuCodeStg.getNote());
                                    itemList.add(itemWeightDto);
                                }
                            }
                            inboundWeightDto.setItemList(itemList);
                            poList.add(inboundWeightDto);
                        }

                        poSkuDto.setPoList(poList);
                        poSkuDtos.add(poSkuDto);
                    }
                    dto.setList(poSkuDtos);
                }
                dtos.add(dto);
            }
        }
        return dtos;
    }

    public void deleteJob(InvStagingJob stagingJob) {
        invStagingJobDao.delete(stagingJob);
    }

    public void deleteJobs(List<InvStagingJob> stagingJobs) {
        invStagingJobDao.deleteAll(stagingJobs);
    }

    public void deleteStaging(InvStaging staging) {
        invStagingDao.delete(staging);
    }

    public void deleteStagings(List<InvStaging> stagings) {
        invStagingDao.deleteAll(stagings);
    }

    public String getWmsPoSkuCodeIncremental() {
        PoSkuCodeStaging result = invInventorySummariesDao.getWmsPoSkuCodeIncremental();
        return result.getWmsPoSkuCode();
    }

    public String determineCodeGrade(PoItemWeightDto skuItemWeight, String skuUuid, Long areaDestinationId) {
        String codeGrade;
        if (Utilities.isBlank(skuItemWeight.getGrade()))
            codeGrade = skuUuid;
        else
            codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? skuUuid : skuItemWeight.getGrade().getValue());

        if (Utilities.isNotBlank(areaDestinationId)) {
            var areaDestination = invWarehouseAreaDao.get(areaDestinationId);
            if (areaDestination != null && areaDestination.getTypeId().equals(WAREHOUSE_AREA_WASTE_TYPE_ID)
                    && !(codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE))) {
                codeGrade = CODE_GRADE_WASTE;
            }
        }
        return codeGrade;
    }

    public InvInventorySummaries determineInventorySummaries(String poSkuCode, String warehouse, InvWarehouseArea area, String skuUuid, String codeGrade, Date expiryDate) {
        logger.info("poSkuCode : {}", poSkuCode);
        logger.info("warehouse : {}", warehouse);
        logger.info("area : {}", area);
        logger.info("skuUuid : {}", skuUuid);
        logger.info("codeGrade : {}", codeGrade);
        logger.info("expiryDate : {}", expiryDate);

        return invInventorySummariesDao.get(poSkuCode, warehouse, area, skuUuid, codeGrade, expiryDate);
    }

    public boolean validateJob(JobSheetDto jobPost) {
        var success = true;
        List<PoSkuDto> listPoSku = jobPost.getList();
        var invWarehouseAreaOri = invWarehouseAreaDao.get(jobPost.getAreaSource());

        for (PoSkuDto itemPoSku : listPoSku) {
            List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();

            for (PoInboundWeightDto skuWeight : listSkuWeight) {
                String poSkuCode = skuWeight.getWmsPoSkuCode();
                Date expiryDate = skuWeight.getExpiryDate() != null ? new Date(skuWeight.getExpiryDate()) : null;
                String codeGradeOri = skuWeight.getCodeGrade();

                InvInventorySummaries invSummariesOri = determineInventorySummaries(poSkuCode, jobPost.getWarehouseSource(),
                        invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri, expiryDate);
                logger.info("validateJob InvInventorySummaries ORI : {}", invSummariesOri);

                String summariesKeyOri = poSkuCode + "#" + jobPost.getWarehouseSource() + "#" + invWarehouseAreaOri.getId() + "#" +
                        itemPoSku.getSkuUuid() + "#" + codeGradeOri + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
                logger.info("validateJob summariesKey ORI : {}", summariesKeyOri);

                List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
                if (Utilities.isNotBlank(listSkuItem)) {
                    for (PoItemWeightDto skuItemWeight : listSkuItem) {
                        if (invSummariesOri == null) {
                            success = false;
                            skuItemWeight.setIsSuccess(Boolean.FALSE);
                            skuItemWeight.setErrorCode(CODE_INVENTORY_SUMMARIES_NOT_FOUND);
                            skuItemWeight.setMessage(MESSAGE_INVENTORY_SUMMARIES_NOT_FOUND);
                        }
                    }
                }
            }
        }

        return success;
    }

    public boolean validateJob(JobSheetDto jobPost, InvStagingJob stagingJob) {
        var success = true;
        List<PoSkuDto> listPoSku = jobPost.getList();
        List<WeightValidation> weightValidations = invStagingDao.getWeightValidations(stagingJob);
        logger.info("weightValidations : {}", weightValidations.size());

        for (PoSkuDto itemPoSku : listPoSku) {
            List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();
            String skuUuid = itemPoSku.getSkuUuid();

            for (PoInboundWeightDto skuWeight : listSkuWeight) {
                String poSkuCode = skuWeight.getWmsPoSkuCode();
                Date expiryDatePo = Utilities.isNotBlank(skuWeight.getExpiryDate()) ? new Date(skuWeight.getExpiryDate()) : null;

                List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
                if (Utilities.isNotBlank(listSkuItem)) {
                    for (PoItemWeightDto skuItemWeight : listSkuItem) {

                        String codeGrade;
                        if (Utilities.isBlank(skuItemWeight.getGrade()))
                            codeGrade = skuUuid;
                        else
                            codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? skuUuid : skuItemWeight.getGrade().getValue());

                        Date expiryDate = skuItemWeight.getExpiryDate() != null ? new Date(skuItemWeight.getExpiryDate()) : expiryDatePo;
                        String singleSummariesKey = poSkuCode + "#" + skuUuid + "#" + codeGrade + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
                        logger.info("singleSummariesKey : {}", singleSummariesKey);

                        WeightValidation weightValidation;
                        if (expiryDate != null) {
                            weightValidation = weightValidations.stream().filter(wv -> wv.getWmsPoSkuCode().equals(poSkuCode)
                                    && wv.getSkuUuid().equals(skuUuid) && wv.getCodeGrade().equals(codeGrade) && expiryDate.equals(wv.getExpiryDate())).findFirst().orElse(null);
                        } else {
                            weightValidation = weightValidations.stream().filter(wv -> wv.getWmsPoSkuCode().equals(poSkuCode)
                                    && wv.getSkuUuid().equals(skuUuid) && wv.getCodeGrade().equals(codeGrade) && wv.getExpiryDate() == null).findFirst().orElse(null);
                        }

                        if (weightValidation != null) {
                            logger.info("weightValidation PO code : {}", weightValidation.getWmsPoSkuCode());
                            logger.info("weightValidation SKU uid : {}", weightValidation.getSkuUuid());
                            logger.info("weightValidation cod grd : {}", weightValidation.getCodeGrade());
                            logger.info("weightValidation exp dte : {}", weightValidation.getExpiryDate());
                            logger.info("weightValidation int wei : {}", weightValidation.getInitialWeight());
                            logger.info("weightValidation qty wei : {}", weightValidation.getQty());
                            logger.info("weightValidation isValid : {}", weightValidation.getValid());

                            if (weightValidation.getValid().equals(0)) {
                                success = false;
                                skuWeight.setInitialWeight(weightValidation.getInitialWeight());    // update to real time weight
                                skuItemWeight.setIsSuccess(Boolean.FALSE);
                                skuItemWeight.setErrorCode(CODE_WEIGHT_EXCEED_INITIAL_WEIGHT);
                                skuItemWeight.setMessage(MESSAGE_WEIGHT_EXCEED_INITIAL_WEIGHT
                                        .replaceAll("\\{poCode}", weightValidation.getWmsPoSkuCode())
                                        .replaceAll("\\{initialWeight}", String.valueOf(weightValidation.getInitialWeight())));
                            }
                        } else {
                            logger.info("weightValidation : {}", weightValidation);
                        }
                    }
                }
            }
        }

        return success;
    }

    public boolean validateJobRepack(JobSheetDto jobPost, InvStagingJob stagingJob) {
        var success = true;
        List<PoSkuDto> listPoSku = jobPost.getList();
        List<WeightValidation> weightValidations = invStagingDao.getWeightValidationsRepack(stagingJob);
        logger.info("weightValidations repack : {}", weightValidations.size());

        for (PoSkuDto itemPoSku : listPoSku) {
            List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();
            String skuUuid = itemPoSku.getSkuUuid();

            for (PoInboundWeightDto skuWeight : listSkuWeight) {
                String poSkuCode = skuWeight.getWmsPoSkuCode();

                List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
                if (Utilities.isNotBlank(listSkuItem)) {
                    for (PoItemWeightDto skuItemWeight : listSkuItem) {
                        Date expiryDate = skuItemWeight.getExpiryDate() != null ? new Date(skuItemWeight.getExpiryDate()) : null;
                        String singleSummariesKey = poSkuCode + "#" + skuUuid + "#" + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
                        logger.info("singleSummariesKey repack : {}", singleSummariesKey);

                        WeightValidation weightValidation;
                        if (expiryDate != null) {
                            weightValidation = weightValidations.stream().filter(wv -> wv.getWmsPoSkuCode().equals(poSkuCode)
                                    && wv.getSkuUuid().equals(skuUuid) && expiryDate.equals(wv.getExpiryDate())).findFirst().orElse(null);
                        } else {
                            weightValidation = weightValidations.stream().filter(wv -> wv.getWmsPoSkuCode().equals(poSkuCode)
                                    && wv.getSkuUuid().equals(skuUuid) && wv.getExpiryDate() == null).findFirst().orElse(null);
                        }

                        if (weightValidation != null) {
                            logger.info("weightValidation PO code : {}", weightValidation.getWmsPoSkuCode());
                            logger.info("weightValidation SKU uid : {}", weightValidation.getSkuUuid());
                            logger.info("weightValidation cod grd : {}", weightValidation.getCodeGrade());
                            logger.info("weightValidation exp dte : {}", weightValidation.getExpiryDate());
                            logger.info("weightValidation int wei : {}", weightValidation.getInitialWeight());
                            logger.info("weightValidation qty wei : {}", weightValidation.getQty());
                        } else {
                            logger.info("weightValidation : {}", weightValidation);
                        }

                        if (weightValidation != null && weightValidation.getValid().equals(0)) {
                            success = false;
                            skuItemWeight.setIsSuccess(Boolean.FALSE);
                            skuItemWeight.setErrorCode(CODE_WEIGHT_EXCEED_INITIAL_WEIGHT);
                            skuItemWeight.setMessage(MESSAGE_WEIGHT_EXCEED_INITIAL_WEIGHT
                                    .replaceAll("\\{poCode}", weightValidation.getWmsPoSkuCode())
                                    .replaceAll("\\{initialWeight}", String.valueOf(weightValidation.getInitialWeight())));
                        }
                    }
                }
            }
        }

        return success;
    }

    public Boolean validateJobRequest(JobPostRequest jobPostRequest) {
        try {
            JobSheetDto jobPost = jobPostRequest.getJobPost();
            List<PoSkuDto> listPOSku = jobPost.getList();
            for (PoSkuDto poSku : listPOSku) {
                if (poSku.getSkuUuid() == null)
                    return false;

                List<PoInboundWeightDto> listPoInbound = poSku.getPoList();
                for (PoInboundWeightDto poInboundWeight : listPoInbound) {
                    if (poInboundWeight.getWmsPoSkuCode() == null)
                        return false;

                    List<PoItemWeightDto> listPoItemWeight = poInboundWeight.getItemList();
                    if (Utilities.isNotBlank(listPoItemWeight) && Boolean.FALSE.equals(listPoItemWeight.isEmpty())) {
                        for (PoItemWeightDto poItemWeight : listPoItemWeight) {
                            if (poItemWeight.getQty() == null)
                                return false;
                        }
                    } else {
                        return false;
                    }
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public JobSheetDto getSavedInvSummariesDTO(JobSheetDto jobRequest, List<InvInventorySummaries> savedSummaries) {
        List<InvInventorySummariesDto> listInvInventorySummariesDto = new ArrayList<>();
        for (InvInventorySummaries invSummaries : savedSummaries) {
            var invSummariesDto = invSummaries.toDto();
            listInvInventorySummariesDto.add(invSummariesDto);
        }

        for (PoSkuDto poSkuDto : jobRequest.getList()) {
            String skuUuid = poSkuDto.getSkuUuid();
            for (PoInboundWeightDto poInboundWeightDto : poSkuDto.getPoList()) {
                String poSkuCode = poInboundWeightDto.getWmsPoSkuCode();
                var inboundExist = listInvInventorySummariesDto.stream().filter(x -> x.getSkuUuid().equals(skuUuid) && x.getWmsPoSkuCode().equals(poSkuCode)).collect(Collectors.toList());
                poInboundWeightDto.setIsSubmitted(Boolean.FALSE.equals(inboundExist.isEmpty()));
            }
        }

        return jobRequest;
    }

    public void setSessionKeyValues(String key, Object data) {
        redisService.setValue(key, data, Long.valueOf(REDIS_DEFAULT_SUBMIT_SESSION), TimeUnit.MINUTES);
    }


    public String createSessionSubmit() {
        Map<String, Object> mapValues = new HashMap<>();
        mapValues.put(ISSUBMITTED, false);
        mapValues.put(STATUS, STATUS_NEW);

        String charKey = Utilities.generateRandomString(5);
        Long keyMilis = new Date().getTime();
        String key = charKey + "_" + keyMilis.toString();
        setSessionKeyValues(key, mapValues);
        return key;
    }

    public Object getSessionSubmit(String key) {
        if (Utilities.isBlank(key))
            return null;

        return redisService.getValue(key);
    }

    public Boolean checkIsKeyExist(String key) {
        if (Utilities.isBlank(key))
            return false;

        return !Utilities.isBlank(this.getSessionSubmit(key));
    }

    public Boolean checkKeyStatus(String key) {
        if (Utilities.isBlank(key))
            return false;

        Map<String, Object> map = (Map<String, Object>) this.getSessionSubmit(key);

        if (map.get(ISSUBMITTED).equals(false) && map.get(STATUS).equals(STATUS_NEW))
            return true;
        else if (map.get(ISSUBMITTED).equals(false) && map.get(STATUS).equals(STATUS_INPROGRESS))
            return false;
        else if (map.get(ISSUBMITTED).equals(true) && map.get(STATUS).equals(STATUS_COMPLETED))
            return false;
        else
            return false;
    }

    public Map<String, InvMenu> getInvMenuMap(Boolean reloadCache) {
        Map<String, InvMenu> menuMap = (Map<String, InvMenu>) redisService.getValue(REDIS_KEY_INV_MENU);
        logger.info("Fetching menu data from redis:{}", menuMap);

        if (Utilities.isBlank(menuMap) || Boolean.TRUE.equals(reloadCache)) {
            var menus = invMenuDao.findAll();
            logger.info("Fetching menu data from inv:{}", menus);
            menuMap = new HashMap<>();
            if (Utilities.isNotBlank(menus)) {
                for (InvMenu menu : menus) {
                    menuMap.put(menu.getMenuCode(), menu);
                }
            }

            redisService.setValue(REDIS_KEY_INV_MENU_MAP, menuMap,
                    Constants.ALLDAY_SESSION_TIMEOUT_MIN, TimeUnit.MINUTES);
            logger.info("Inv menu  size : {}", menuMap.values().size());
        }

        return menuMap;

    }

    public List<InvMenu> getInvMenuListByCode(List<String> listCodeMenu) {
        var menuList = this.getInvMenuMap(false).values();

        List<InvMenu> listMenu = new ArrayList<>();

        if (Utilities.isNotBlank(listCodeMenu)) {
            for (String codeMenu : listCodeMenu) {
                var menu = menuList.stream().filter(x -> x.getMenuCode().equalsIgnoreCase(codeMenu))
                        .findFirst().orElse(null);
                if (Utilities.isNotBlank(menu)) {
                    listMenu.add(menu);
                }
            }
        }

        return listMenu;
    }

    public List<InvWarehouseArea> getWarehouseArea(boolean reloadCache) {

        List<InvWarehouseArea> areaMap = (List<InvWarehouseArea>) redisService.getValue(REDIS_KEY_WAREHOUSE_AREA);

        if (Utilities.isBlank(areaMap) || reloadCache) {
            logger.info("Fetching warehouse area data from DB");
            areaMap = invWarehouseAreaDao.findAll();
            redisService.setValue(REDIS_KEY_WAREHOUSE_AREA, areaMap, DEFAULT_WMS_USER_TIMEOUT_MIN, TimeUnit.MINUTES);
        }
        logger.info("warehouse area size:{}", areaMap);
        return areaMap;
    }

    public InvWarehouseArea getAreaByWarehouseUuidAndTypeId(String warehouseUuid, Integer typeId) {

        var warehouseArea = this.getWarehouseArea(false);

        var result = warehouseArea.stream()
                .filter(x -> x.getWarehouseUuid().equals(warehouseUuid) && x.getTypeId().equals(typeId) && x.isActive() == Boolean.TRUE)
                .findAny();

        return result.orElse(null);
    }

    public InvWarehouseArea getWarehouseAreaById(Long areaId) {
        List<InvWarehouseArea> areaList = getWarehouseArea(false);

        Optional<InvWarehouseArea> result = areaList.stream().filter(x -> x.getId().equals(areaId)).findFirst();

        return result.orElse(null);
    }


    public List<SkuLocationDetailDto> getSkuLocationDetail(String warehouseCode,String areaId, List<String> skuNumbers){
       var warehouse = ossService.getWarehouseByCode(warehouseCode);
        logger.info("warehouse:{}",warehouse.getCode());
       var area = getWarehouseAreaById(Long.parseLong(areaId));
        logger.info("area:{}",area.getAreaName());

       var listSku = ossService.getSkuByListSkuNumber(skuNumbers);
        logger.info("list sku from oss exist:{}",Utilities.objToJsonString(listSku));

       var listSkuUuid = listSku.stream().map( x -> x.getId()).collect(Collectors.toList());
       var listLocationSkus = invInventorySummariesDao.findLocationBySkuUuids(listSkuUuid,warehouse.getId(),area.getId());
       logger.info("list location sku size exist:{}",Utilities.objToJsonString(listLocationSkus));
       List<SkuLocationDetailDto> listSkulocationDetail = new ArrayList<>();
       if(Utilities.isNotBlank(listLocationSkus)){
           for(InvSkuSummariesLocationDetail item: listLocationSkus){
               var skuSummaries = listSku.stream().filter(x -> x.getId().equalsIgnoreCase(item.getSkuUuid())).findAny().orElse(null);
               SkuLocationDetailDto skuLocationItem = new SkuLocationDetailDto();
               skuLocationItem.setContainerCode(Utilities.isNotBlank(item.getContainerCode())?item.getContainerCode():null);
               skuLocationItem.setPalletCode(Utilities.isNotBlank(item.getPalletCode())?item.getPalletCode():null);
               skuLocationItem.setShelfCode(Utilities.isNotBlank(item.getShelfCode())?item.getShelfCode():null);
               skuLocationItem.setQty(item.getQty());
               skuLocationItem.setArea(area.getAreaName());
               skuLocationItem.setExpiryDate(Utilities.isNotBlank(item.getExpiryDate())?item.getExpiryDate():null);
               if(Utilities.isNotBlank(skuSummaries)){
                   skuLocationItem.setImageLg(skuSummaries.getImageLg());
                   skuLocationItem.setImageMd(skuSummaries.getImageMd());
                   skuLocationItem.setImageSm(skuSummaries.getImageSm());
                   skuLocationItem.setSkuBarcode(skuSummaries.getSkuBarCode());
                   skuLocationItem.setSkuDescription(skuSummaries.getSkuDescription());
                   skuLocationItem.setSkuNumber(skuSummaries.getSkuNumber());
                   skuLocationItem.setUomCode(skuSummaries.getUomCode());
                   skuLocationItem.setId(skuSummaries.getId());
                   skuLocationItem.setWarehouseCode(warehouseCode);

               }
               listSkulocationDetail.add(skuLocationItem);
           }
           return listSkulocationDetail;
       }
        else{
            return null;
       }
    }
}
