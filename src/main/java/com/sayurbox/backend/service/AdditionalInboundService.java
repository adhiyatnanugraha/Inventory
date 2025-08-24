package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.projection.PoBySkuId;
import com.sayurbox.backend.persistence.projection.RowValidationInvSummaries;
import com.sayurbox.backend.request.InboundJobPostRequest;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.sayurbox.backend.util.Constants.*;

@Service
@Slf4j
public class AdditionalInboundService extends BaseService {
    @Autowired
    private HttpService httpService;

    @Autowired
    private OssService ossService;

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

    public InboundJobPostRequest validateJobRequest(InboundJobPostRequest jobPost)
    {
        logger.debug("Inbound History Save : {}", jobPost.getList().size());
        if(jobPost.getList().isEmpty()){
            jobPost.setIsSuccess(false);
        }
        return jobPost;
    }

    public List<InvInventorySummaries> submitInbound(JobSheetDto jobPost, String email)
    {
        var jobSheetDto = inventoryService.saveStaging(jobPost,1,email,CODE_TRANSACTION_INBOUND);
        var stagingJob = invStagingJobDao.get(jobSheetDto.getId(),CODE_TRANSACTION_INBOUND);
        List<InvStaging> listStaging = invStagingDao.getDetailsByJob(stagingJob);
        List<InvInventoryHistory> result = this.saveInvHistory(listStaging,email);
        logger.debug("Inbound History Save : {}", result.size());
        return this.saveSummaries(result, email);
    }

    public InboundJobSheetDto submitInboundCsv(InboundJobPostRequest jobPostRequest, String email)
    {
        InboundJobSheetDto inboundJobSheetDto = new InboundJobSheetDto();
        if (Utilities.isNotBlank(jobPostRequest.getSource()) && jobPostRequest.getSource().equals(UPLOAD_TEXT)) {
            InboundSkuHistoryDto histories = this.saveInvHistoryCsv(jobPostRequest, email);
            List<InvInventorySummaries> listSavedSummaries = this.saveSummaries(histories.getListHistory(), email);
            logger.debug("Additional Inbound summaries size : {}", listSavedSummaries.size());
            inboundJobSheetDto.setIsSuccess(histories.getIsSuccess());
            inboundJobSheetDto.setList(histories.getList());
        }
        return inboundJobSheetDto;
    }

    public List<JobSheetDto> getUnfinishedEntries(String email) {
        return inventoryService.getUnfinishedEntriesInbound(email);
    }

    public List<InvInventoryHistory> saveInvHistory(List<InvStaging> listStaging,String email){
        List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
        for (InvStaging stagingItem: listStaging){
            var itemInvHistory = new InvInventoryHistory();
            var invStagingJob = stagingItem.getInvStagingJob();
            Long areaId = invStagingJob.getAreaSource().getId();
            String warehouse = invStagingJob.getWarehouseSource();
            String poSkuCode = stagingItem.getWmsPoSkuCode();
            logger.info("poSkuCode:{}",poSkuCode);
            var supplierId = "";
            var supplierName = "";
            var uom = "";
            List<InvInventorySummaries> listInvSumarries = invInventorySummariesDao.findAllByWmsPoSkuCode(poSkuCode);

            if(Boolean.FALSE.equals(listInvSumarries.isEmpty())){
                supplierId = listInvSumarries.get(0).getSupplierUuid();
                supplierName = listInvSumarries.get(0).getSupplierName();
                uom = listInvSumarries.get(0).getUom();
            }

            itemInvHistory.setAreaDestination(areaId);
            itemInvHistory.setAreaSource(areaId);
            itemInvHistory.setCodeGrade(stagingItem.getCodeGrade());
            itemInvHistory.setCodeTransaction(Constants.CODE_TRANSACTION_INBOUND);
            itemInvHistory.setExpiryDate(stagingItem.getExpiryDate());
            itemInvHistory.setInboundDate(stagingItem.getInboundDate());
            itemInvHistory.setInvStaging(stagingItem);
            itemInvHistory.setQty(stagingItem.getQty());
            itemInvHistory.setRipenessLevel(stagingItem.getRipenessLevel());
            itemInvHistory.setSkuUuid(stagingItem.getSkuUuid());
            itemInvHistory.setSupplierName(supplierName);
            itemInvHistory.setSupplierUuid(supplierId);
            itemInvHistory.setUom(uom);
            itemInvHistory.setWarehouseDestination(warehouse);
            itemInvHistory.setWarehouseSource(warehouse);
            itemInvHistory.setWmsPoSkuCode(poSkuCode);
            itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
            itemInvHistory.setCreatedBy(email);
            itemInvHistory.setUploadPhotos(stagingItem.getUploadPhotos());
            itemInvHistory.setWasteType(stagingItem.getWasteType());
            listInventoryHistory.add(itemInvHistory);
        }

        List<InvInventoryHistory> result = invInventoryHistoryDao.saveAll(listInventoryHistory);
        logger.debug("submit inventory history : {}", result);
        return result;
    }

    public static List<InboundSkuDto> removeDuplicates(List<InboundSkuDto> list)
    {
        List<InboundSkuDto> newList = new ArrayList<>();
        for (InboundSkuDto element : list) {
            if (!newList.contains(element)) {

                newList.add(element);
            }
        }

        return newList;
    }

    public InboundSkuHistoryDto saveInvHistoryCsv(InboundJobPostRequest jobPost, String email){
        InboundSkuHistoryDto inboundSkuHistoryDto = new InboundSkuHistoryDto();
        List<InvInventoryHistory> listInventoryHistory = new ArrayList<>();
        List<InboundSkuDto> listPoSku = jobPost.getList();

        for (InboundSkuDto itemPoSku: listPoSku){
            var itemInvHistory = new InvInventoryHistory();

            if(Utilities.isBlank(itemPoSku.getInboundDate())) {
                itemPoSku.setErrorMessage("Inbound Date is empty");
                itemPoSku.setIsSuccess(false);
                inboundSkuHistoryDto.setIsSuccess(false);
                continue;
            }

            String warehouse = itemPoSku.getWarehouseId();
            if(Utilities.isBlank(warehouse)){
                itemPoSku.setErrorMessage("Warehouse is empty");
                itemPoSku.setIsSuccess(false);
                inboundSkuHistoryDto.setIsSuccess(false);
                continue;
            }

            String skuId = itemPoSku.getSkuUuid();
            if(Utilities.isBlank(skuId)){
                itemPoSku.setErrorMessage("skuId is empty");
                itemPoSku.setIsSuccess(false);
                inboundSkuHistoryDto.setIsSuccess(false);
                continue;
            }

            String photo = itemPoSku.getPhoto();
            if(Utilities.isBlank(photo)){
                itemPoSku.setErrorMessage("photo is empty");
                itemPoSku.setIsSuccess(false);
                inboundSkuHistoryDto.setIsSuccess(false);
                continue;
            }

            String uom = itemPoSku.getUnitOfMeassures();
            if(Utilities.isBlank(uom)){
                itemPoSku.setErrorMessage("uom is empty");
                itemPoSku.setIsSuccess(false);
                inboundSkuHistoryDto.setIsSuccess(false);
                continue;
            }

            if(itemPoSku.getUnitOfMeassures().equals("gram")){
                uom = "kg";
            }

            String poSkuCode = itemPoSku.getPoSku();
            if(Utilities.isBlank(poSkuCode)){
                poSkuCode = "1";
            }

            for(InvInventoryHistory itemHistoryPo: listInventoryHistory){
                if(Objects.equals(skuId, itemHistoryPo.getSkuUuid())
                        && Objects.equals(warehouse, itemHistoryPo.getWarehouseDestination())){
                    itemPoSku.setIsSuccess(false);
                    itemPoSku.setErrorMessage("Duplicate Data");
                    inboundSkuHistoryDto.setIsSuccess(false);
                }
            }

            List<InvWarehouseArea> areas = this.invWarehouseAreaDao.findByWarehouseUuidAndTypeId(warehouse, WAREHOUSE_AREA_STORAGE_TYPE_ID);

            logger.debug("submit 2 inv history : {}", areas);
            Long areaId;
            if (Utilities.isNotBlank(areas)) areaId = areas.get(0).getId();
            else{
                itemPoSku.setIsSuccess(false);
                itemPoSku.setErrorMessage("Area Storage not found");
                inboundSkuHistoryDto.setIsSuccess(false);
                continue;
            }


            Date inboundDate = new Date(itemPoSku.getInboundDate());
            Date expiryDate = itemPoSku.getExpiryDate() != null ? new Date(itemPoSku.getExpiryDate()) : null;
            double qty =  Double.parseDouble(itemPoSku.getQty());

            if(Utilities.isBlank(itemPoSku.getQty())){
                qty = 0D;
            }

            var supplierId = supplierDefaultUuid;
            var supplierName = supplierDefaultName;
            InvInventorySummaries invSummaries;
            Integer parentId = null;

            invSummaries = invInventorySummariesDao.findSkuByWarehouse(warehouse,skuId);
            if(Utilities.isNotBlank(invSummaries)){
                String areaName = "";
                if(Utilities.isNotBlank(invSummaries.getArea())){
                    areaName = invSummaries.getArea().getAreaName();
                }
                itemPoSku.setErrorMessage("Summary is already exist at area : "+areaName);
                itemPoSku.setIsSuccess(false);
                inboundSkuHistoryDto.setIsSuccess(false);
                continue;
            }

            itemInvHistory.setAreaDestination(areaId);
            itemInvHistory.setCodeGrade(skuId);
            itemInvHistory.setCodeTransaction(Constants.CODE_TRANSACTION_INBOUND);
            itemInvHistory.setExpiryDate(expiryDate);
            itemInvHistory.setInboundDate(inboundDate);
            itemInvHistory.setSkuUuid(skuId);
            itemInvHistory.setSupplierName(supplierName);
            itemInvHistory.setSupplierUuid(supplierId);
            itemInvHistory.setUom(uom);
            itemInvHistory.setWarehouseDestination(warehouse);
            itemInvHistory.setWmsPoSkuCode(poSkuCode);
            itemInvHistory.setCreatedAt(Utilities.getCurrentDateTime());
            itemInvHistory.setCreatedBy(email);
            itemInvHistory.setParentId(parentId);
            itemInvHistory.setQty(qty);
            itemInvHistory.setPhotos(photo);
            itemInvHistory.setNote("inbounded from file upload");

            //item default
            itemInvHistory.setInvStaging(null);
            itemInvHistory.setRipenessLevel(null);
            itemInvHistory.setIsUnpack(false);
            itemInvHistory.setWarehouseSource(null);
            itemInvHistory.setAreaSource(null);
            listInventoryHistory.add(itemInvHistory);
        }

        List<InvInventoryHistory> result = invInventoryHistoryDao.saveAll(listInventoryHistory);
        inboundSkuHistoryDto.setListHistory(result);
        inboundSkuHistoryDto.setList(listPoSku);
        logger.debug("submit 3 inv history : {}", result);
        return inboundSkuHistoryDto;
    }

    private List<InvInventorySummaries> saveSummaries(List<InvInventoryHistory> invHistories, String email){
        Map<String, InvInventorySummaries> summariesHolder = new HashMap<>();
        logger.info("inv history:{}",invHistories);
        for(InvInventoryHistory invInventoryHistory :invHistories) {
            String poWmsSkuCode = invInventoryHistory.getWmsPoSkuCode();
            String warehouse = invInventoryHistory.getWarehouseDestination();
            List<InvWarehouseArea> areas = this.invWarehouseAreaDao.findByWarehouseUuidAndTypeId(warehouse, WAREHOUSE_AREA_STORAGE_TYPE_ID);
            Long areaId = Utilities.isNotBlank(areas) ? areas.get(0).getId() : 0;
            var invArea = invWarehouseAreaDao.get(areaId);
            String codeGrade = invInventoryHistory.getCodeGrade();

            String skuUuid = invInventoryHistory.getSkuUuid();
            var expiryDate = Utilities.convertDateToString(invInventoryHistory.getExpiryDate());

            String mapKeySource = poWmsSkuCode + "#" + warehouse + "#" + areaId + "#" +
                    skuUuid +"#"+ codeGrade  + (invInventoryHistory.getExpiryDate() != null ? "#" + expiryDate : "");
            logger.info("mapKey : {}", mapKeySource);

            logger.info("Additional Inbound submit - key-poWmsSkuCode:{}", poWmsSkuCode);
            logger.info("Additional Inbound submit - key-warehouse:{}", warehouse);
            logger.info("Additional Inbound submit - key-invArea:{}", invArea);
            logger.info("Additional Inbound submit - key-skuUuid:{}", skuUuid);
            logger.info("Additional Inbound submit - key-codeGrade:{}", codeGrade);
            logger.info("Additional Inbound submit - key-expiryDate:{}", invInventoryHistory.getExpiryDate());

            String uom = invInventoryHistory.getUom();
            if(uom.equals("gram")){
                uom = "kg";
            }

            var newItemSummaries = new InvInventorySummaries();
            newItemSummaries.setWarehouse(invInventoryHistory.getWarehouseDestination());
            newItemSummaries.setWmsPoSkuCode(invInventoryHistory.getWmsPoSkuCode());
            newItemSummaries.setCodeGrade(codeGrade);
            newItemSummaries.setExpiryDate(invInventoryHistory.getExpiryDate());
            newItemSummaries.setArea(invArea);
            newItemSummaries.setSkuUuid(skuUuid);
            newItemSummaries.setQty(invInventoryHistory.getQty());
            newItemSummaries.setInboundDate(invInventoryHistory.getInboundDate());
            newItemSummaries.setIsActive(true);
            newItemSummaries.setSupplierName(invInventoryHistory.getSupplierName());
            newItemSummaries.setSupplierUuid(invInventoryHistory.getSupplierUuid());
            newItemSummaries.setUom(uom);
            newItemSummaries.setCreatedAt(Utilities.getCurrentDateTime());
            newItemSummaries.setCreatedBy(email);
            newItemSummaries.setPhotos(invInventoryHistory.getPhotos());
            newItemSummaries.setNote("inbounded from file upload");
            invInventorySummariesDao.save(newItemSummaries);

            summariesHolder.put(mapKeySource, newItemSummaries);
        }

        List<InvInventorySummaries> listUpdate = invInventorySummariesDao.saveAll(new ArrayList<>(summariesHolder.values()));
        logger.info("list Additional Inbound update summaries:{}",listUpdate);
        return listUpdate;
    }

    public JobSheetDto saveInbound(JobSheetDto jobPost, String email)
    {
        return inventoryService.saveStaging(jobPost,0,email, CODE_TRANSACTION_INBOUND);
    }

    public List<String>getListSkuUuid(JobSheetDto jobPost){
        List<String> skuIds = new ArrayList<>();
        List<PoSkuDto> listPoSku = jobPost.getList();
        for(PoSkuDto itemPoSku:listPoSku){
            skuIds.add(itemPoSku.getSkuUuid());
        }
        return skuIds;
    }

    public PoBySkuIdDto getPoBySkuIdInbound(String warehouseId,String skuId){
        long start = new Date().getTime();
        List<PoBySkuId> listPoBySkuId = invInventorySummariesDao.findPoBySkuIdInbound(warehouseId,skuId);
        logger.debug("list Po item by sku uuid: {}", listPoBySkuId);
        List<PoItem> listPoItem = new ArrayList<>();
        for (PoBySkuId item : listPoBySkuId){
            if(item.getInitialWeight() > 0) {
                listPoItem.add(new PoItem(item.getWmsPoSkuCode(), item.getSkuUuid(), null, null,
                        item.getInboundDate().getTime(), item.getInitialWeight(), item.getUom(),
                        item.getExpiryDate() != null ? item.getExpiryDate().getTime() : null,
                        item.getSupplierId(), item.getSupplierName(), item.getCodeGrade(), item.getInboundQty(), null, null));
            }
        }

        var poBySkuId = new PoBySkuIdDto();
        if(Utilities.isNotBlank(listPoBySkuId)){
            Double totalWeight = listPoItem.stream().mapToDouble(PoItem::getInitialWeight).reduce(0,(a, b) -> a + b);
            poBySkuId.setSkuUuid(listPoBySkuId.get(0).getSkuUuid());
            poBySkuId.setTotalWeight(totalWeight);
            poBySkuId.setPoItems(listPoItem);
        }
        logger.debug("list Po by sku uuid : {}", poBySkuId);
        long end = new Date().getTime();
        float timeSecs = getElapsedSeconds(start, end);
        logger.info("Done Inbound PoBySkuId {} warehouseId {} in {} seconds", skuId, warehouseId, timeSecs);
        return poBySkuId;
    }

    public List<RowValidInvSummariesDto> rowValidationInvSummaries(List<String> wmsPoSkuCodes) {
        List<RowValidationInvSummaries> listRowValidationinvSummaries = invInventorySummariesDao.rowValidationUploadInvSummaries(wmsPoSkuCodes);
        List<RowValidInvSummariesDto> listRowValidationResponse = new ArrayList<>();
        if(Utilities.isNotBlank(listRowValidationinvSummaries)) {
            for (RowValidationInvSummaries itemRow : listRowValidationinvSummaries) {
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
        return listRowValidationResponse;
    }
}
