package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.*;
import com.sayurbox.backend.persistence.projection.PoBySkuId;
import com.sayurbox.backend.persistence.projection.RowValidationInvSummaries;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.sayurbox.backend.util.Constants.*;

@Service
@Slf4j
public class StockTakeService extends BaseService {
    @Autowired
    private HttpService httpService;

    @Autowired
    private OssService ossService;

    @Autowired
    private StockBalanceService stockBalanceService;

    @Autowired
    private InvStagingJobDao invStagingJobDao;

    @Autowired
    private InvStagingDao invStagingDao;

    @Autowired
    private InvInventoryHistoryDao invInventoryHistoryDao;

    @Autowired
    private InvInventorySummariesDao invInventorySummariesDao;

    @Autowired
    private InvWarehouseAreaDao invWarehouseAreaDao;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private InvCodeDescriptionDao invCodeDescriptionDao;


    public List<JobSheetDto> getUnfinishedEntries(String email) {
        return inventoryService.getUnfinishedEntriesStockTake(email);
    }

    public PoBySkuIdDto getPoBySkuId(String warehouseId, Long areaId, String skuId, Boolean zeroQuantity, String uom) {
        long start = new Date().getTime();
        List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoBySkuIdStockTakeWithZero(warehouseId, areaId, skuId, zeroQuantity);
        logger.debug("listPoBySkuId size: {}", Utilities.isBlank(listPoBySkuId) ? 0 : listPoBySkuId.size());

//        if(Utilities.isNotBlank(uom))
//            listPoBySkuId = listPoBySkuId.stream().filter(x -> x.getUom().trim().equalsIgnoreCase(uom.trim())).collect(Collectors.toList());

        List<PoItem> listPoItem = new ArrayList<>();
        for (PoBySkuId item : listPoBySkuId) {
            if (Boolean.FALSE.equals(zeroQuantity) && item.getInitialWeight() == 0)
                continue;

            listPoItem.add(new PoItem(item.getWmsPoSkuCode(), item.getSkuUuid(), null, null,
                    item.getInboundDate().getTime(), item.getInitialWeight(), item.getUom(), item.getExpiryDate() != null ? item.getExpiryDate().getTime() : null,
                    item.getSupplierId(), item.getSupplierName(), item.getCodeGrade(), item.getInboundQty(), null, null));
        }

        var poBySkuId = new PoBySkuIdDto();
        if (Utilities.isNotBlank(listPoBySkuId)) {
            Double totalWeight = listPoItem.stream().mapToDouble(PoItem::getInitialWeight).reduce(0, (a, b) -> a + b);
            poBySkuId.setSkuUuid(listPoBySkuId.get(0).getSkuUuid());
            poBySkuId.setTotalWeight(totalWeight);
            poBySkuId.setPoItems(listPoItem);
        }

        logger.debug("poBySkuId : {}", poBySkuId);
        long end = new Date().getTime();
        float timeSecs = getElapsedSeconds(start, end);
        logger.info("Done StockTake PoBySkuId {} warehouseId {} in {} seconds", skuId, warehouseId, timeSecs);
        return poBySkuId;
    }

    public List<PoItem> getPoByPoSkuCode(String warehouseId, Long areaId, String wmsPoSkuCode) {
        long start = new Date().getTime();
        List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoByPoSkuCodeStockTake(warehouseId, areaId, wmsPoSkuCode);

        List<PoItem> poItems = new ArrayList<>();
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
        logger.debug("poItems : {}", poItems);
        long end = new Date().getTime();
        float timeSecs = getElapsedSeconds(start, end);
        logger.info("Done StockTake PoByPoSkuCode {} warehouseId {} in {} seconds", wmsPoSkuCode, warehouseId, timeSecs);
        return poItems;
    }

    public List<InvInventoryHistory> saveInvHistory(List<InvStaging> listStaging, String email) {
        List<InvCodeDescription> listWaste = invCodeDescriptionDao.findGradeWaste();
        List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
        for (InvStaging stagingItem : listStaging) {
            var itemInvHistory = new InvInventoryHistory();
            var invStagingJob = stagingItem.getInvStagingJob();
            logger.info("staging job:{}", invStagingJob);
            Long areaSourceId = invStagingJob.getAreaSource().getId();
            Long areaDestinationId = invStagingJob.getAreaDestination().getId();
            String note = stagingItem.getNote();

            String codeGrade = Utilities.isBlank(stagingItem.getCodeGrade()) ? stagingItem.getSkuUuid() : stagingItem.getCodeGrade();
            Integer ripenessLevel = Utilities.isBlank(stagingItem.getRipenessLevel()) ? 0 : stagingItem.getRipenessLevel();

            if (Utilities.isNotBlank(codeGrade) && !codeGrade.equals("-")) {
                InvCodeDescription wasteCodeDesc = listWaste.stream().filter(x -> codeGrade.equals(x.getCode())).findAny().orElse(null);
                if (Utilities.isNotBlank(wasteCodeDesc)) {
                    var whsArea = invWarehouseAreaDao.findByWarehouseUuidAndAreaName(invStagingJob.getWarehouseDestination(), "waste");
                    areaDestinationId = whsArea.getId();
                }
            }

            String warehouseSource = invStagingJob.getWarehouseSource();
            String warehouseDestination = invStagingJob.getWarehouseDestination();
            String codeTransaction = invStagingJob.getCodeTransaction();
            String poSkuCode = stagingItem.getWmsPoSkuCode();
            logger.info("poSkuCode:{}", poSkuCode);
            var supplierId = "";
            var supplierName = "";
            List<InvInventorySummaries> listInvSumarries = invInventorySummariesDao.findAllByWmsPoSkuCode(poSkuCode);

            if (Boolean.FALSE.equals(listInvSumarries.isEmpty())) {
                supplierId = listInvSumarries.get(0).getSupplierUuid();
                supplierName = listInvSumarries.get(0).getSupplierName();
            }

            itemInvHistory.setAreaDestination(areaDestinationId);
            itemInvHistory.setAreaSource(areaSourceId);
            itemInvHistory.setCodeGrade(codeGrade);
            itemInvHistory.setCodeTransaction(codeTransaction);
            itemInvHistory.setExpiryDate(stagingItem.getExpiryDate());
            itemInvHistory.setInboundDate(stagingItem.getInboundDate());
            itemInvHistory.setInvStaging(stagingItem);
            itemInvHistory.setPhotos(stagingItem.getPhotos());
            itemInvHistory.setQty(stagingItem.getQty());
            itemInvHistory.setRipenessLevel(ripenessLevel);
            itemInvHistory.setSkuUuid(stagingItem.getSkuUuid());
            itemInvHistory.setSupplierName(supplierName);
            itemInvHistory.setSupplierUuid(supplierId);
            itemInvHistory.setUom(stagingItem.getUom());
            itemInvHistory.setWarehouseDestination(warehouseDestination);
            itemInvHistory.setWarehouseSource(warehouseSource);
            itemInvHistory.setWmsPoSkuCode(poSkuCode);
            itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
            itemInvHistory.setCreatedBy(email);
            itemInvHistory.setNote(note);
            itemInvHistory.setQtyUos(stagingItem.getQtyUos());
            itemInvHistory.setQtyPackSize(stagingItem.getQtyPackSize());
            listInventoryHistory.add(itemInvHistory);
        }

        List<InvInventoryHistory> result = invInventoryHistoryDao.saveAll(listInventoryHistory);
        logger.debug("submit inv history : {}", result);
        return result;
    }

    public List<InvInventoryHistory> saveInvHistory(JobSheetDto jobPost, String email) {
        List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
        List<PoSkuDto> listPoSku = jobPost.getList();
        for (PoSkuDto itemPoSku : listPoSku) {
            String skuUuid = itemPoSku.getSkuUuid();
            String uom = itemPoSku.getUnitOfMeassures();
            List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();
            for (PoInboundWeightDto skuWeight : listSkuWeight) {
                String poSkuCode = skuWeight.getWmsPoSkuCode();
                if (Utilities.isNotBlank(poSkuCode) && Utilities.isNotBlank(skuUuid)) {
                    Long expiryDateOri = skuWeight.getExpiryDate();
                    Long inboundDate = skuWeight.getInboundDate();
                    String supplierUuid = skuWeight.getSupplierId();
                    String supplierName = skuWeight.getSupplierName();

                    List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
                    if (Utilities.isNotBlank(listSkuItem)) {
                        for (PoItemWeightDto skuItemWeight : listSkuItem) {
                            String codeGrade;
                            if (Utilities.isBlank(skuItemWeight.getGrade())) {
                                codeGrade = skuUuid;
                            } else {
                                codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? skuUuid : skuItemWeight.getGrade().getValue());
                            }

                            Integer ripenessLevel;
                            if (Utilities.isBlank(skuItemWeight.getRipeness())) {
                                ripenessLevel = 0;
                            } else {
                                ripenessLevel = (Utilities.isBlank(skuItemWeight.getRipeness().getValue()) ? 0 : Integer.parseInt(skuItemWeight.getRipeness().getValue()));
                            }

                            Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? null : skuItemWeight.getQty();
                            Integer pack = Utilities.isBlank(skuItemWeight.getPack()) ? null : skuItemWeight.getPack();
                            String note = Utilities.isBlank(skuItemWeight.getNote()) ? null : skuItemWeight.getNote();
                            Long expiryDate = skuItemWeight.getExpiryDate() != null ? skuItemWeight.getExpiryDate() : expiryDateOri;
                            Double qtyUos = Utilities.isBlank(skuItemWeight.getQtyUos()) ? null : skuItemWeight.getQtyUos();
                            Double qtyPackSize = Utilities.isBlank(skuItemWeight.getQtyPackSize()) ? null : skuItemWeight.getQtyPackSize();

                            var itemInvHistory = new InvInventoryHistory();
                            itemInvHistory.setAreaDestination(jobPost.getAreaDestination());
                            itemInvHistory.setAreaSource(jobPost.getAreaSource());
                            itemInvHistory.setCodeGrade(codeGrade);
                            itemInvHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_TAKE);
                            itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
                            itemInvHistory.setCreatedBy(email);
                            itemInvHistory.setExpiryDate(expiryDate != null ? new Date(expiryDate) : null);
                            itemInvHistory.setInboundDate(inboundDate != null ? new Date(inboundDate) : null);
                            itemInvHistory.setNote(note);
                            itemInvHistory.setPack(pack);
                            itemInvHistory.setPhotos(itemPoSku.getPhoto());
                            itemInvHistory.setQty(qty);
                            itemInvHistory.setRipenessLevel(ripenessLevel);
                            itemInvHistory.setSkuUuid(skuUuid);
                            itemInvHistory.setSupplierName(supplierName);
                            itemInvHistory.setSupplierUuid(supplierUuid);
                            itemInvHistory.setUom(uom);
                            itemInvHistory.setWarehouseDestination(jobPost.getWarehouseDestination());
                            itemInvHistory.setWarehouseSource(jobPost.getWarehouseSource());
                            itemInvHistory.setWmsPoSkuCode(poSkuCode);
                            itemInvHistory.setQtyUos(qtyUos);
                            itemInvHistory.setQtyPackSize(qtyPackSize);
                            listInventoryHistory.add(itemInvHistory);
                        }
                    }
                }
            }
        }

        List<InvInventoryHistory> result = invInventoryHistoryDao.saveAll(listInventoryHistory);
        logger.debug("Stock take listInventoryHistory : {}", result);
        return result;
    }

    @Transactional
    public List<InvInventorySummaries> saveSummaries(JobSheetDto jobPost, String email) {
        List<PoSkuDto> listPoSku = jobPost.getList();
        Map<String, InvInventorySummaries> summariesHolder = new HashMap<>();
        var invWarehouseAreaOri = invWarehouseAreaDao.get(jobPost.getAreaDestination());

        for (PoSkuDto itemPoSku : listPoSku) {
            String uom = itemPoSku.getUnitOfMeassures();
            List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();

            for (PoInboundWeightDto skuWeight : listSkuWeight) {
                String poSkuCode = skuWeight.getWmsPoSkuCode();
                Date expiryDateOri = skuWeight.getExpiryDate() != null ? new Date(skuWeight.getExpiryDate()) : null;
                Date inboundDate = skuWeight.getInboundDate() != null ? new Date(skuWeight.getInboundDate()) : null;
                String supplierUuid = skuWeight.getSupplierId();
                String supplierName = skuWeight.getSupplierName();
                String codeGradeOri = skuWeight.getCodeGrade();
                Double totalQty = 0D;

                InvInventorySummaries invSummariesOri = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseDestination(),
                        invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri, expiryDateOri);
                logger.info(STOCK_TAKE_LIST_UPDATE, invSummariesOri);

                String summariesKeyOri = poSkuCode + "#" + jobPost.getWarehouseDestination() + "#" + invWarehouseAreaOri.getId() + "#" +
                        itemPoSku.getSkuUuid() + "#" + codeGradeOri + (expiryDateOri != null ? "#" + dateFormat.format(expiryDateOri) : "");
                logger.info(SUMMARY_KEY_ORI, summariesKeyOri);

                Double initialWeight = skuWeight.getInitialWeight() != null ? skuWeight.getInitialWeight() : invSummariesOri.getQty();
                logger.info(INITIAL_WEIGHT_PO_SKU_CODE, poSkuCode, initialWeight);

                List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
                if (Utilities.isNotBlank(listSkuItem)) {
                    for (PoItemWeightDto skuItemWeight : listSkuItem) {
                        String codeGrade;
                        if (Utilities.isBlank(skuItemWeight.getGrade())) {
                            codeGrade = itemPoSku.getSkuUuid();
                        } else {
                            codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? itemPoSku.getSkuUuid() : skuItemWeight.getGrade().getValue());
                        }

                        Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? 0 : skuItemWeight.getQty();
                        Date expiryDate = skuItemWeight.getExpiryDate() != null ? new Date(skuItemWeight.getExpiryDate()) : expiryDateOri;

                        String skuUuid;
                        if (codeGrade.equals(itemPoSku.getSkuUuid()) || codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
                            skuUuid = itemPoSku.getSkuUuid();
                        } else {
                            skuUuid = codeGrade;
                        }

                        var invWarehouseArea = invWarehouseAreaDao.get(jobPost.getAreaDestination());
                        if (codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
                            List<InvWarehouseArea> wasteAreas = this.invWarehouseAreaDao.findByWarehouseUuidAndTypeId(jobPost.getWarehouseDestination(), WAREHOUSE_AREA_WASTE_TYPE_ID);

                            if (Utilities.isNotBlank(wasteAreas)) {
                                invWarehouseArea = wasteAreas.get(0);
                            }
                        }

                        InvInventorySummaries invSummaries = inventoryService.determineInventorySummaries(poSkuCode,
                                jobPost.getWarehouseDestination(), invWarehouseArea, skuUuid, codeGrade, expiryDate);
                        logger.info(INV_INVENTORY_SUMMARIES, invSummaries);

                        String summariesKey = poSkuCode + "#" + jobPost.getWarehouseDestination() + "#" + invWarehouseArea.getId() + "#" +
                                skuUuid + "#" + codeGrade + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
                        logger.info(SUMMARY_KEY, summariesKey);

                        if (Utilities.isNotBlank(invSummaries)) {
                            logger.info(ATTEMPTING_UPDATE_STOCK_TAKE_SUMMARIES, invSummaries.getWmsPoSkuCode());
                            if (summariesHolder.get(summariesKey) != null) {
                                logger.info(EXISTING_STOKE_STAKE_SUMMARIES_FOUND, summariesKey);
                                summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);
                            } else {
                                logger.info(EXISTING_STOKE_STAKE_SUMMARIES_NOT_FOUND, summariesKey);
                                if (skuUuid.equals(codeGrade) && codeGrade.equals(codeGradeOri)) {
                                    logger.info(UPDATE_EXISTING_ORIGINAL_STOCK_TAKE_QTY, summariesKey);
                                    invSummaries.setQty(qty);
                                } else {
                                    logger.info(UPDATE_EXISTING_STOCK_TAKE_QTY, summariesKey);
                                    invSummaries.setQty(invSummaries.getQty() + qty);
                                }
                                invSummaries.setUpdatedBy(email);
                                invSummaries.setUpdatedAt(Utilities.getCurrentDateTime());
                                summariesHolder.put(summariesKey, invSummaries);
                            }
                        } else {
                            logger.info("Attempting to insert stock take summaries poSkuCode : {}", poSkuCode);
                            if (summariesHolder.get(summariesKey) != null) {
                                logger.info(NEW_STOCK_TAKE_SUMMARIES_FOUND, summariesKey);
                                summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);
                            } else {
                                logger.info(NEW_STOCK_TAKE_SUMMARIES_NOT_FOUND, summariesKey);
                                var newItemSummaries = new InvInventorySummaries();
                                newItemSummaries.setWarehouse(jobPost.getWarehouseDestination());
                                newItemSummaries.setWmsPoSkuCode(poSkuCode);
                                newItemSummaries.setCodeGrade(codeGrade);
                                newItemSummaries.setExpiryDate(expiryDate);
                                newItemSummaries.setArea(invWarehouseArea);
                                newItemSummaries.setSkuUuid(skuUuid);
                                newItemSummaries.setQty(qty);
                                newItemSummaries.setInboundDate(inboundDate);
                                newItemSummaries.setIsActive(true);
                                newItemSummaries.setSupplierName(supplierName);
                                newItemSummaries.setSupplierUuid(supplierUuid);
                                newItemSummaries.setUom(Utilities.isNotBlank(skuItemWeight.getUom()) ? skuItemWeight.getUom() : uom);
                                newItemSummaries.setCreatedAt(Utilities.getCurrentDateTime());
                                newItemSummaries.setCreatedBy(email);
                                newItemSummaries.setPhotos(itemPoSku.getPhoto());
                                summariesHolder.put(summariesKey, newItemSummaries);
                            }
                        }
                        totalQty += qty;
                    }
                    logger.info(TOTAL_QTY_PO_SKU_CODE, poSkuCode, totalQty);

                    if (totalQty.equals(initialWeight)) {
                        logger.info(TOTAL_QTY_EQUAL_INITIAL_WEIGHT_FOR_STOKE_TAKE, summariesKeyOri);
                        if (summariesHolder.get(summariesKeyOri) == null) {
                            logger.info(UPDATING_NON_EXISTING, summariesKeyOri);
                            invSummariesOri.setQty(0D);
                            invSummariesOri.setUpdatedBy(email);
                            invSummariesOri.setUpdatedAt(Utilities.getCurrentDateTime());
                            summariesHolder.put(summariesKeyOri, invSummariesOri);
                        }
                    } else {
                        Double gapQty = initialWeight - totalQty;
                        logger.info(GAP_QTY_IS_FOR_STOCK_TAKE_SUMMARY_KEY, gapQty, summariesKeyOri);

                        if (summariesHolder.get(summariesKeyOri) == null) {
                            logger.info(UPDATING_NON_EXISTING, summariesKeyOri);
                            invSummariesOri.setQty(0D);
                            invSummariesOri.setUpdatedBy(email);
                            invSummariesOri.setUpdatedAt(Utilities.getCurrentDateTime());
                            summariesHolder.put(summariesKeyOri, invSummariesOri);
                        }

                        var gapInvHistory = new InvInventoryHistory();
                        gapInvHistory.setAreaDestination(jobPost.getAreaDestination());
                        gapInvHistory.setAreaSource(jobPost.getAreaSource());
                        gapInvHistory.setCodeGrade(invSummariesOri.getCodeGrade());
                        gapInvHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_TAKE);
                        gapInvHistory.setExpiryDate(invSummariesOri.getExpiryDate());
                        gapInvHistory.setInboundDate(invSummariesOri.getInboundDate());
                        gapInvHistory.setQty(gapQty);
                        gapInvHistory.setRipenessLevel(0);
                        gapInvHistory.setSkuUuid(invSummariesOri.getSkuUuid());
                        gapInvHistory.setSupplierName(invSummariesOri.getSupplierName());
                        gapInvHistory.setSupplierUuid(invSummariesOri.getSupplierUuid());
                        gapInvHistory.setUom(invSummariesOri.getUom());
                        gapInvHistory.setWarehouseDestination(jobPost.getWarehouseDestination());
                        gapInvHistory.setWarehouseSource(jobPost.getWarehouseSource());
                        gapInvHistory.setWmsPoSkuCode(invSummariesOri.getWmsPoSkuCode());
                        gapInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
                        gapInvHistory.setCreatedBy(email);
                        gapInvHistory.setNote(Constants.STOCK_GAP_TEXT);
                        invInventoryHistoryDao.save(gapInvHistory);    // save gap history
                    }
                }
            }
        }

        logger.info(STOCK_TAKE_LIST_UPDATE_SUMMARIES, summariesHolder.values());
        List<InvInventorySummaries> listUpdate = invInventorySummariesDao.saveAll(new ArrayList<>(summariesHolder.values()));
        logger.info(STOCK_TAKE_LIST_UPDATE, listUpdate);
        return listUpdate;
    }

    @Transactional
    public List<InvInventorySummaries> saveHistoryAndSummaries(JobSheetDto jobPost, String email) {
        List<PoSkuDto> listPoSku = jobPost.getList();
        Map<String, InvInventorySummaries> summariesHolder = new HashMap<>();
        var invWarehouseAreaOri = invWarehouseAreaDao.get(jobPost.getAreaDestination());

        for (PoSkuDto itemPoSku : listPoSku) {
            String uom = itemPoSku.getUnitOfMeassures();
            List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();

            for (PoInboundWeightDto skuWeight : listSkuWeight) {
                String poSkuCode = skuWeight.getWmsPoSkuCode();
                Date expiryDateOri = skuWeight.getExpiryDate() != null ? new Date(skuWeight.getExpiryDate()) : null;
                Date inboundDate = skuWeight.getInboundDate() != null ? new Date(skuWeight.getInboundDate()) : null;
                String supplierUuid = skuWeight.getSupplierId();
                String supplierName = skuWeight.getSupplierName();
                String codeGradeOri = skuWeight.getCodeGrade();

                Double totalQty = 0D;

                InvInventorySummaries invSummariesOri = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseDestination(),
                        invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri, expiryDateOri);
                logger.info(STOCK_TAKE_LIST_UPDATE, invSummariesOri);

                String summariesKeyOri = poSkuCode + "#" + jobPost.getWarehouseDestination() + "#" + invWarehouseAreaOri.getId() + "#" +
                        itemPoSku.getSkuUuid() + "#" + codeGradeOri + (expiryDateOri != null ? "#" + dateFormat.format(expiryDateOri) : "");
                logger.info(SUMMARY_KEY_ORI, summariesKeyOri);

                Double initialWeight = skuWeight.getInitialWeight() != null ? skuWeight.getInitialWeight() : invSummariesOri.getQty();
                logger.info(INITIAL_WEIGHT_PO_SKU_CODE, poSkuCode, initialWeight);

                List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
                if (Utilities.isNotBlank(listSkuItem)) {
                    for (PoItemWeightDto skuItemWeight : listSkuItem) {
                        String codeGrade;
                        if (Utilities.isBlank(skuItemWeight.getGrade())) {
                            codeGrade = itemPoSku.getSkuUuid();
                        } else {
                            codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? itemPoSku.getSkuUuid() : skuItemWeight.getGrade().getValue());
                        }

                        Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? 0D : skuItemWeight.getQty();
                        Date expiryDate = skuItemWeight.getExpiryDate() != null ? new Date(skuItemWeight.getExpiryDate()) : expiryDateOri;

                        // save history
                        InvInventoryHistory history = saveHistory(poSkuCode, skuItemWeight, itemPoSku.getSkuUuid(), jobPost.getWarehouseSource(),
                                jobPost.getWarehouseDestination(), jobPost.getAreaSource(), jobPost.getAreaDestination(), expiryDate, inboundDate,
                                supplierUuid, supplierName, itemPoSku.getUnitOfMeassures(), itemPoSku.getPhoto(), email);

                        // save summaries
                        String skuUuid;
                        if (codeGrade.equals(itemPoSku.getSkuUuid()) || codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
                            skuUuid = itemPoSku.getSkuUuid();
                        } else {
                            skuUuid = codeGrade;
                        }

                        var invWarehouseArea = invWarehouseAreaDao.get(jobPost.getAreaDestination());
                        if (codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
                            List<InvWarehouseArea> wasteAreas = this.invWarehouseAreaDao.findByWarehouseUuidAndTypeId(jobPost.getWarehouseDestination(), WAREHOUSE_AREA_WASTE_TYPE_ID);

                            if (Utilities.isNotBlank(wasteAreas)) {
                                invWarehouseArea = wasteAreas.get(0);
                            }
                        }

                        InvInventorySummaries invSummaries = inventoryService.determineInventorySummaries(poSkuCode,
                                jobPost.getWarehouseDestination(), invWarehouseArea, skuUuid, codeGrade, expiryDate);
                        logger.info(INV_INVENTORY_SUMMARIES, invSummaries);

                        String summariesKey = poSkuCode + "#" + jobPost.getWarehouseDestination() + "#" + invWarehouseArea.getId() + "#" +
                                skuUuid + "#" + codeGrade + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
                        logger.info(SUMMARY_KEY, summariesKey);

                        Double previousQtyAreaSource;
                        double afterQtyAreaSource;
                        if (Utilities.isNotBlank(invSummaries)) {
                            logger.info(ATTEMPTING_UPDATE_STOCK_TAKE_SUMMARIES, invSummaries.getWmsPoSkuCode());
                            if (summariesHolder.get(summariesKey) != null) {
                                logger.info(EXISTING_STOKE_STAKE_SUMMARIES_FOUND, summariesKey);
                                previousQtyAreaSource = summariesHolder.get(summariesKey).getQty();
                                afterQtyAreaSource = summariesHolder.get(summariesKey).getQty() + qty;

                                summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);
                            } else {
                                logger.info(EXISTING_STOKE_STAKE_SUMMARIES_NOT_FOUND, summariesKey);
                                if (skuUuid.equals(codeGrade) && codeGrade.equals(codeGradeOri)) {
                                    logger.info(UPDATE_EXISTING_ORIGINAL_STOCK_TAKE_QTY, summariesKey);
                                    previousQtyAreaSource = invSummaries.getQty();
                                    afterQtyAreaSource = qty;

                                    invSummaries.setQty(qty);
                                } else {
                                    logger.info(UPDATE_EXISTING_STOCK_TAKE_QTY, summariesKey);
                                    previousQtyAreaSource = invSummaries.getQty();
                                    afterQtyAreaSource = invSummaries.getQty() + qty;

                                    invSummaries.setQty(invSummaries.getQty() + qty);
                                }
                                invSummaries.setUpdatedBy(email);
                                invSummaries.setUpdatedAt(Utilities.getCurrentDateTime());

                                if(Utilities.isNotBlank(itemPoSku.getOriginalUom()) && Utilities.isNotBlank(uom)){
                                    if(!itemPoSku.getOriginalUom().equalsIgnoreCase(uom)){
                                        var originalUom = itemPoSku.getOriginalUom();
                                        if(originalUom.equalsIgnoreCase("gram") || originalUom.equalsIgnoreCase("kg")) {
                                            invSummaries.setUom("kg");
                                        } else {
                                            invSummaries.setUom(itemPoSku.getOriginalUom());
                                        }
                                    }
                                }


                                summariesHolder.put(summariesKey, invSummaries);
                            }

                            // save stock balance
                            stockBalanceService.save(history, invSummaries, null, previousQtyAreaSource, afterQtyAreaSource,
                                    null, null, CODE_TRANSACTION_STOCK_TAKE, email);
                        } else {
                            logger.info(LOG_STOCK_TAKE_SUMMARIES, poSkuCode);
                            if (summariesHolder.get(summariesKey) != null) {
                                logger.info(NEW_STOCK_TAKE_SUMMARIES_FOUND, summariesKey);
                                previousQtyAreaSource = summariesHolder.get(summariesKey).getQty();
                                afterQtyAreaSource = summariesHolder.get(summariesKey).getQty() + qty;

                                summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);

                                // save stock balance
                                stockBalanceService.save(history, summariesHolder.get(summariesKey), null, previousQtyAreaSource, afterQtyAreaSource,
                                        null, null, CODE_TRANSACTION_STOCK_TAKE, email);
                            } else {
                                logger.info(NEW_STOCK_TAKE_SUMMARIES_NOT_FOUND, summariesKey);
                                previousQtyAreaSource = 0D;
                                afterQtyAreaSource = qty;

                                var newItemSummaries = new InvInventorySummaries();
                                newItemSummaries.setWarehouse(jobPost.getWarehouseDestination());
                                newItemSummaries.setWmsPoSkuCode(poSkuCode);
                                newItemSummaries.setCodeGrade(codeGrade);
                                newItemSummaries.setExpiryDate(expiryDate);
                                newItemSummaries.setArea(invWarehouseArea);
                                newItemSummaries.setSkuUuid(skuUuid);
                                newItemSummaries.setQty(qty);
                                newItemSummaries.setInboundDate(inboundDate);
                                newItemSummaries.setIsActive(true);
                                newItemSummaries.setSupplierName(supplierName);
                                newItemSummaries.setSupplierUuid(supplierUuid);
                                newItemSummaries.setUom(Utilities.isNotBlank(skuItemWeight.getUom()) ? skuItemWeight.getUom() : uom);
                                newItemSummaries.setCreatedAt(Utilities.getCurrentDateTime());
                                newItemSummaries.setCreatedBy(email);
                                newItemSummaries.setPhotos(itemPoSku.getPhoto());
                                invInventorySummariesDao.save(newItemSummaries);
                                summariesHolder.put(summariesKey, newItemSummaries);

                                // save stock balance
                                stockBalanceService.save(history, newItemSummaries, null, previousQtyAreaSource, afterQtyAreaSource,
                                        null, null, CODE_TRANSACTION_STOCK_TAKE, email);
                            }
                        }
                        totalQty += qty;
                    }
                    logger.info(TOTAL_QTY_PO_SKU_CODE, poSkuCode, totalQty);

                    if (totalQty.equals(initialWeight)) {
                        logger.info(TOTAL_QTY_EQUAL_INITIAL_WEIGHT_FOR_STOKE_TAKE, summariesKeyOri);
                        if (summariesHolder.get(summariesKeyOri) == null) {
                            logger.info(UPDATING_NON_EXISTING, summariesKeyOri);
                            // save stock balance
                            stockBalanceService.save(null, invSummariesOri, null, invSummariesOri.getQty(), 0D,
                                    null, null, CODE_TRANSACTION_STOCK_TAKE, email);

                            invSummariesOri.setQty(0D);
                            invSummariesOri.setUpdatedBy(email);
                            invSummariesOri.setUpdatedAt(Utilities.getCurrentDateTime());
                            summariesHolder.put(summariesKeyOri, invSummariesOri);
                        }
                    } else {
                        Double gapQty = initialWeight - totalQty;
                        logger.info(GAP_QTY_IS_FOR_STOCK_TAKE_SUMMARY_KEY, gapQty, summariesKeyOri);

                        if (summariesHolder.get(summariesKeyOri) == null) {
                            logger.info(UPDATING_NON_EXISTING, summariesKeyOri);
                            // save stock balance
                            stockBalanceService.save(null, invSummariesOri, null, invSummariesOri.getQty(), 0D,
                                    null, null, CODE_TRANSACTION_STOCK_TAKE, email);

                            invSummariesOri.setQty(0D);
                            invSummariesOri.setUpdatedBy(email);
                            invSummariesOri.setUpdatedAt(Utilities.getCurrentDateTime());
                            summariesHolder.put(summariesKeyOri, invSummariesOri);
                        }


                        var gapInvHistory = new InvInventoryHistory();
                        gapInvHistory.setAreaDestination(jobPost.getAreaDestination());
                        gapInvHistory.setAreaSource(jobPost.getAreaSource());
                        gapInvHistory.setCodeGrade(invSummariesOri.getCodeGrade());
                        gapInvHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_TAKE);
                        gapInvHistory.setExpiryDate(invSummariesOri.getExpiryDate());
                        gapInvHistory.setInboundDate(invSummariesOri.getInboundDate());
                        gapInvHistory.setQty(gapQty);
                        gapInvHistory.setRipenessLevel(0);
                        gapInvHistory.setSkuUuid(invSummariesOri.getSkuUuid());
                        gapInvHistory.setSupplierName(invSummariesOri.getSupplierName());
                        gapInvHistory.setSupplierUuid(invSummariesOri.getSupplierUuid());
                        gapInvHistory.setUom(invSummariesOri.getUom());
                        gapInvHistory.setWarehouseDestination(jobPost.getWarehouseDestination());
                        gapInvHistory.setWarehouseSource(jobPost.getWarehouseSource());
                        gapInvHistory.setWmsPoSkuCode(invSummariesOri.getWmsPoSkuCode());
                        gapInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
                        gapInvHistory.setCreatedBy(email);
                        gapInvHistory.setNote(Constants.STOCK_GAP_TEXT);
                        invInventoryHistoryDao.save(gapInvHistory);    // save gap history
                    }
                }
            }
        }

        return invInventorySummariesDao.saveAll(new ArrayList<>(summariesHolder.values()));
    }

    @Transactional
    public List<InvInventorySummaries> saveSummariesPrevious(JobSheetDto jobPost, String email) {
        List<PoSkuDto> listPoSku = jobPost.getList();
        Map<String, InvInventorySummaries> summariesHolder = new HashMap<>();
        var invWarehouseAreaOri = invWarehouseAreaDao.get(jobPost.getAreaDestination());

        for (PoSkuDto itemPoSku : listPoSku) {
            String uom = itemPoSku.getUnitOfMeassures();
            List<PoInboundWeightDto> listSkuWeight = itemPoSku.getPoList();

            for (PoInboundWeightDto skuWeight : listSkuWeight) {
                String poSkuCode = skuWeight.getWmsPoSkuCode();
                Date expiryDateOri = skuWeight.getExpiryDate() != null ? new Date(skuWeight.getExpiryDate()) : null;
                Date inboundDate = skuWeight.getInboundDate() != null ? new Date(skuWeight.getInboundDate()) : null;
                String supplierUuid = skuWeight.getSupplierId();
                String supplierName = skuWeight.getSupplierName();
                String codeGradeOri = skuWeight.getCodeGrade();
                Integer ripenessLevelOri = 0;
                Double totalQty = 0D;

                InvInventorySummaries invSummariesOri = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseDestination(),
                        invWarehouseAreaOri, itemPoSku.getSkuUuid(), codeGradeOri, expiryDateOri);    //ripenessLevelOri
                logger.info(STOCK_TAKE_LIST_UPDATE, invSummariesOri);

                String summariesKeyOri = poSkuCode + "#" + jobPost.getWarehouseDestination() + "#" + invWarehouseAreaOri.getId() + "#" +
                        itemPoSku.getSkuUuid() + "#" + codeGradeOri + "#" + ripenessLevelOri + (expiryDateOri != null ? "#" + dateFormat.format(expiryDateOri) : "");
                logger.info(SUMMARY_KEY_ORI, summariesKeyOri);

                Double initialWeight = skuWeight.getInitialWeight() != null ? skuWeight.getInitialWeight() : invSummariesOri.getQty();
                logger.info(INITIAL_WEIGHT_PO_SKU_CODE, poSkuCode, initialWeight);

                List<PoItemWeightDto> listSkuItem = skuWeight.getItemList();
                if (Utilities.isNotBlank(listSkuItem)) {
                    for (PoItemWeightDto skuItemWeight : listSkuItem) {
                        String codeGrade;
                        if (Utilities.isBlank(skuItemWeight.getGrade())) {
                            codeGrade = itemPoSku.getSkuUuid();
                        } else {
                            codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? itemPoSku.getSkuUuid() : skuItemWeight.getGrade().getValue());
                        }

                        Integer ripenessLevel;
                        if (Utilities.isBlank(skuItemWeight.getRipeness())) {
                            ripenessLevel = ripenessLevelOri;
                        } else {
                            ripenessLevel = (Utilities.isBlank(skuItemWeight.getRipeness().getValue()) ? ripenessLevelOri : Integer.parseInt(skuItemWeight.getRipeness().getValue()));
                        }

                        Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? 0 : skuItemWeight.getQty();
                        Date expiryDate = skuItemWeight.getExpiryDate() != null ? new Date(skuItemWeight.getExpiryDate()) : expiryDateOri;

                        String skuUuid;
                        if (codeGrade.equals(itemPoSku.getSkuUuid()) || codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
                            skuUuid = itemPoSku.getSkuUuid();
                        } else {
                            skuUuid = codeGrade;
                        }

                        var invWarehouseArea = invWarehouseAreaDao.get(jobPost.getAreaDestination());
                        if (codeGrade.equals(CODE_GRADE_WASTE) || codeGrade.equals(CODE_GRADE_SEMI_WASTE)) {
                            List<InvWarehouseArea> wasteAreas = this.invWarehouseAreaDao.findByWarehouseUuidAndTypeId(jobPost.getWarehouseDestination(), WAREHOUSE_AREA_WASTE_TYPE_ID);

                            if (Utilities.isNotBlank(wasteAreas)) {
                                invWarehouseArea = wasteAreas.get(0);
                                ripenessLevel = 0;
                            }
                        }

                        InvInventorySummaries invSummaries = inventoryService.determineInventorySummaries(poSkuCode, jobPost.getWarehouseDestination(),
                                invWarehouseArea, skuUuid, codeGrade, expiryDate);    //ripenessLevel
                        logger.info(INV_INVENTORY_SUMMARIES, invSummaries);

                        String summariesKey = poSkuCode + "#" + jobPost.getWarehouseDestination() + "#" + invWarehouseArea.getId() + "#" +
                                skuUuid + "#" + codeGrade + "#" + ripenessLevel + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
                        logger.info(SUMMARY_KEY, summariesKey);

                        if (Utilities.isNotBlank(invSummaries)) {
                            logger.info(ATTEMPTING_UPDATE_STOCK_TAKE_SUMMARIES, invSummaries.getWmsPoSkuCode());
                            if (summariesHolder.get(summariesKey) != null) {
                                logger.info(EXISTING_STOKE_STAKE_SUMMARIES_FOUND, summariesKey);
                                summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);
                            } else {
                                logger.info(EXISTING_STOKE_STAKE_SUMMARIES_NOT_FOUND, summariesKey);
                                if (skuUuid.equals(codeGrade) && codeGrade.equals(codeGradeOri) && ripenessLevel.equals(ripenessLevelOri)) {
                                    logger.info(UPDATE_EXISTING_ORIGINAL_STOCK_TAKE_QTY, summariesKey);
                                    invSummaries.setQty(qty);
                                } else {
                                    logger.info(UPDATE_EXISTING_STOCK_TAKE_QTY, summariesKey);
                                    invSummaries.setQty(invSummaries.getQty() + qty);
                                }
                                invSummaries.setUpdatedBy(email);
                                invSummaries.setUpdatedAt(Utilities.getCurrentDateTime());
                                summariesHolder.put(summariesKey, invSummaries);
                            }
                        } else {
                            logger.info(LOG_STOCK_TAKE_SUMMARIES, poSkuCode);
                            if (summariesHolder.get(summariesKey) != null) {
                                logger.info(NEW_STOCK_TAKE_SUMMARIES_FOUND, summariesKey);
                                summariesHolder.get(summariesKey).setQty(summariesHolder.get(summariesKey).getQty() + qty);
                            } else {
                                logger.info(NEW_STOCK_TAKE_SUMMARIES_NOT_FOUND, summariesKey);
                                var newItemSummaries = new InvInventorySummaries();
                                newItemSummaries.setWarehouse(jobPost.getWarehouseDestination());
                                newItemSummaries.setWmsPoSkuCode(poSkuCode);
                                newItemSummaries.setCodeGrade(codeGrade);
                                newItemSummaries.setExpiryDate(expiryDate);
                                newItemSummaries.setArea(invWarehouseArea);
                                newItemSummaries.setSkuUuid(skuUuid);
                                newItemSummaries.setQty(qty);
                                newItemSummaries.setInboundDate(inboundDate);
                                newItemSummaries.setIsActive(true);
                                newItemSummaries.setSupplierName(supplierName);
                                newItemSummaries.setSupplierUuid(supplierUuid);
                                newItemSummaries.setUom(Utilities.isNotBlank(skuItemWeight.getUom()) ? skuItemWeight.getUom() : uom);
                                newItemSummaries.setCreatedAt(Utilities.getCurrentDateTime());
                                newItemSummaries.setCreatedBy(email);
                                newItemSummaries.setPhotos(itemPoSku.getPhoto());
                                summariesHolder.put(summariesKey, newItemSummaries);
                            }
                        }
                        totalQty += qty;
                    }
                    logger.info(TOTAL_QTY_PO_SKU_CODE, poSkuCode, totalQty);

                    if (totalQty.equals(initialWeight)) {
                        logger.info(TOTAL_QTY_EQUAL_INITIAL_WEIGHT_FOR_STOKE_TAKE, summariesKeyOri);
                        if (summariesHolder.get(summariesKeyOri) == null) {
                            logger.info(UPDATING_NON_EXISTING, summariesKeyOri);
                            invSummariesOri.setQty(0D);
                            invSummariesOri.setUpdatedBy(email);
                            invSummariesOri.setUpdatedAt(Utilities.getCurrentDateTime());
                            summariesHolder.put(summariesKeyOri, invSummariesOri);
                        }
                    } else {
                        Double gapQty = initialWeight - totalQty;
                        logger.info(GAP_QTY_IS_FOR_STOCK_TAKE_SUMMARY_KEY, gapQty, summariesKeyOri);

                        if (summariesHolder.get(summariesKeyOri) == null) {
                            logger.info(UPDATING_NON_EXISTING, summariesKeyOri);
                            invSummariesOri.setQty(0D);
                            invSummariesOri.setUpdatedBy(email);
                            invSummariesOri.setUpdatedAt(Utilities.getCurrentDateTime());
                            summariesHolder.put(summariesKeyOri, invSummariesOri);
                        }

                        var gapInvHistory = new InvInventoryHistory();
                        gapInvHistory.setAreaDestination(jobPost.getAreaDestination());
                        gapInvHistory.setAreaSource(jobPost.getAreaSource());
                        gapInvHistory.setCodeGrade(invSummariesOri.getCodeGrade());
                        gapInvHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_TAKE);
                        gapInvHistory.setExpiryDate(invSummariesOri.getExpiryDate());
                        gapInvHistory.setInboundDate(invSummariesOri.getInboundDate());
                        gapInvHistory.setQty(gapQty);
                        gapInvHistory.setSkuUuid(invSummariesOri.getSkuUuid());
                        gapInvHistory.setSupplierName(invSummariesOri.getSupplierName());
                        gapInvHistory.setSupplierUuid(invSummariesOri.getSupplierUuid());
                        gapInvHistory.setUom(invSummariesOri.getUom());
                        gapInvHistory.setWarehouseDestination(jobPost.getWarehouseDestination());
                        gapInvHistory.setWarehouseSource(jobPost.getWarehouseSource());
                        gapInvHistory.setWmsPoSkuCode(invSummariesOri.getWmsPoSkuCode());
                        gapInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
                        gapInvHistory.setCreatedBy(email);
                        gapInvHistory.setNote(Constants.STOCK_GAP_TEXT);
                        invInventoryHistoryDao.save(gapInvHistory);    // save gap history
                    }
                }
            }
        }

        logger.info(STOCK_TAKE_LIST_UPDATE_SUMMARIES, summariesHolder.values());
        List<InvInventorySummaries> listUpdate = invInventorySummariesDao.saveAll(new ArrayList<>(summariesHolder.values()));
        logger.info(STOCK_TAKE_LIST_UPDATE, listUpdate);
        return listUpdate;
    }

    public JobSheetDto saveStockTake(JobSheetDto jobPost, String email) {
        return inventoryService.saveStaging(jobPost, 0, email, CODE_TRANSACTION_STOCK_TAKE);
    }

    public List<String> getListSkuUuid(JobSheetDto jobPost) {
        List<String> skuIds = new ArrayList<>();
        List<PoSkuDto> listPoSku = jobPost.getList();
        for (PoSkuDto itemPoSku : listPoSku) {
            skuIds.add(itemPoSku.getSkuUuid());
        }
        return skuIds;
    }


    @Transactional
    public JobPostResponse submitStockTake(JobPostRequest jobPostRequest, String email) {
        long start = new Date().getTime();
        JobSheetDto jobPost = jobPostRequest.getJobPost();
        Boolean success = Boolean.TRUE;
        if (Utilities.isNotBlank(jobPostRequest.getSource()) && jobPostRequest.getSource().equalsIgnoreCase(UPLOAD_TEXT)) {
            success = inventoryService.validateJob(jobPost);
            if (Boolean.TRUE.equals(success)) {

                List<InvInventorySummaries> listSavedSummaries = this.saveHistoryAndSummaries(jobPost, email);
                logger.debug("size saved summaries : {}", listSavedSummaries.size());

            }

            long end = new Date().getTime();
            float timeSecs = getElapsedSeconds(start, end);
            logger.info("Done processing upload StockTake {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
        } else {

            var jobSheetDto = inventoryService.saveStaging(jobPost, 1, email, CODE_TRANSACTION_STOCK_TAKE);
            var jobSheet = invStagingJobDao.get(jobSheetDto.getId(), CODE_TRANSACTION_STOCK_TAKE);
            List<InvStaging> listStaging = invStagingDao.getDetailsByJob(jobSheet);
            logger.debug("size Staging : {}", listStaging.size());
            List<InvInventorySummaries> listInvSummaries = this.saveHistoryAndSummaries(jobPost, email);
            logger.debug("size Inv Summaries : {}", listInvSummaries.size());


            long end = new Date().getTime();
            float timeSecs = getElapsedSeconds(start, end);
            logger.info("Done processing StockTake {} PO SKUs in {} seconds", jobPost.getList().size(), timeSecs);
        }

        return new JobPostResponse(success, jobPost);

    }

    public List<RowValidInvSummariesDto> rowValidationInvSummaries(List<String> wmsPoSkuCodes) {
        long start = new Date().getTime();
        List<RowValidationInvSummaries> rowValidationInvSummaries = invInventorySummariesDao.rowValidationUploadInvSummaries(wmsPoSkuCodes);
        List<RowValidInvSummariesDto> listRowValidationResponse = new ArrayList<>();
        if (Utilities.isNotBlank(rowValidationInvSummaries)) {
            for (RowValidationInvSummaries itemRow : rowValidationInvSummaries) {
                var item = new RowValidInvSummariesDto(itemRow.getWmsPoSkuCode());
                item.setSupplierUuid(itemRow.getSupplierUuid());
                item.setSupplierName(itemRow.getSupplierName());
                item.setExpiryDate(itemRow.getExpiryDate() != null ? itemRow.getExpiryDate().getTime() : null);
                item.setInboundDate(itemRow.getInboundDate() != null ? itemRow.getInboundDate().getTime() : null);
                item.setUom(itemRow.getUom());
                item.setPhotos(itemRow.getPhotos());
                item.setIsExist(true);
                listRowValidationResponse.add(item);
            }
        }
        logger.debug("list row validation : {}", listRowValidationResponse);
        long end = new Date().getTime();
        float timeSecs = getElapsedSeconds(start, end);
        logger.info("Done StockTake rowValidation {} PoSkuCodes in {} seconds", wmsPoSkuCodes.size(), timeSecs);
        return listRowValidationResponse;
    }

    private InvInventoryHistory saveHistory(String poSkuCode, PoItemWeightDto skuItemWeight, String skuUuid, String warehouseSource, String warehouseDestination,
                                            Long areaSourceId, Long areaDestinationId, Date expiryDate, Date inboundDate, String supplierUuid, String supplierName,
                                            String uom, String photo, String email) {
        String codeGrade;
        if (Utilities.isBlank(skuItemWeight.getGrade())) {
            codeGrade = skuUuid;
        } else {
            codeGrade = (Utilities.isBlank(skuItemWeight.getGrade().getValue()) ? skuUuid : skuItemWeight.getGrade().getValue());
        }

        int ripenessLevel;
        if (Utilities.isBlank(skuItemWeight.getRipeness())) {
            ripenessLevel = 0;
        } else {
            ripenessLevel = (Utilities.isBlank(skuItemWeight.getRipeness().getValue()) ? 0 : Integer.parseInt(skuItemWeight.getRipeness().getValue()));
        }

        Double qty = Utilities.isBlank(skuItemWeight.getQty()) ? null : skuItemWeight.getQty();
        Integer pack = Utilities.isBlank(skuItemWeight.getPack()) ? null : skuItemWeight.getPack();
        String note = Utilities.isBlank(skuItemWeight.getNote()) ? null : skuItemWeight.getNote();
        Double qtyUos = Utilities.isBlank(skuItemWeight.getQtyUos()) ? null : skuItemWeight.getQtyUos();
        Double qtyPackSize = Utilities.isBlank(skuItemWeight.getQtyPackSize()) ? null : skuItemWeight.getQtyPackSize();
        String reason = Utilities.isBlank(skuItemWeight.getReason())? null : skuItemWeight.getReason().getValue();


        var itemInvHistory = new InvInventoryHistory();
        itemInvHistory.setAreaSource(areaSourceId);
        itemInvHistory.setAreaDestination(areaDestinationId);
        itemInvHistory.setCodeGrade(codeGrade);
        itemInvHistory.setCodeTransaction(CODE_TRANSACTION_STOCK_TAKE);
        itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
        itemInvHistory.setCreatedBy(email);
        itemInvHistory.setExpiryDate(expiryDate);
        itemInvHistory.setInboundDate(inboundDate);
        itemInvHistory.setNote(note);
        itemInvHistory.setPack(pack);
        itemInvHistory.setPhotos(photo);
        itemInvHistory.setQty(qty);
        itemInvHistory.setRipenessLevel(ripenessLevel);
        itemInvHistory.setSkuUuid(skuUuid);
        itemInvHistory.setSupplierName(supplierName);
        itemInvHistory.setSupplierUuid(supplierUuid);
        itemInvHistory.setUom(uom);
        itemInvHistory.setWarehouseSource(warehouseSource);
        itemInvHistory.setWarehouseDestination(warehouseDestination);
        itemInvHistory.setWmsPoSkuCode(poSkuCode);
        itemInvHistory.setQtyUos(qtyUos);
        itemInvHistory.setQtyPackSize(qtyPackSize);
        itemInvHistory.setReason(reason);
        invInventoryHistoryDao.save(itemInvHistory);

        return itemInvHistory;
    }

    public JobPostResponse reloadQuantity(JobSheetDto jobPost) {
        String warehouseSource = jobPost.getWarehouseSource();
        var areaSource = invWarehouseAreaDao.get(jobPost.getAreaSource());

        List<PoSkuDto> poSkuList = jobPost.getList();
        for (PoSkuDto poSku : poSkuList) {
            String skuUuid = poSku.getSkuUuid();

            List<PoInboundWeightDto> listInboundWeight = poSku.getPoList();
            for (PoInboundWeightDto poInboundWeight : listInboundWeight) {
                String poSkuCode = poInboundWeight.getWmsPoSkuCode();
                String codeGrade = Utilities.isNotBlank(poInboundWeight.getCodeGrade()) ? poInboundWeight.getCodeGrade() : skuUuid;
                Date expiryDate = Utilities.isNotBlank(poInboundWeight.getExpiryDate()) ? new Date(poInboundWeight.getExpiryDate()) : null;

                String summariesKey = poSkuCode + "#" + warehouseSource + "#" + areaSource.getId() + "#" +
                        skuUuid + "#" + codeGrade + (expiryDate != null ? "#" + dateFormat.format(expiryDate) : "");
                logger.info(SUMMARY_KEY, summariesKey);

                InvInventorySummaries invSummaries = inventoryService.determineInventorySummaries(poSkuCode, warehouseSource,
                        areaSource, skuUuid, codeGrade, expiryDate);
                logger.info(INV_INVENTORY_SUMMARIES, invSummaries);

                if (invSummaries != null) {
                    poInboundWeight.setInitialWeight(invSummaries.getQty());
                }
            }

            Double totalWeight = listInboundWeight.stream().mapToDouble(PoInboundWeightDto::getInitialWeight).reduce(0, Double::sum);
            poSku.setTotalQty(String.valueOf(totalWeight));
        }

        return new JobPostResponse(true, jobPost);
    }
}
