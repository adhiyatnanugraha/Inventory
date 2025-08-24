package com.sayurbox.backend.service;


import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.InvCodeDescriptionDao;
import com.sayurbox.backend.persistence.dao.InvStorageShelfDao;
import com.sayurbox.backend.persistence.domain.InvStorageShelf;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.request.StorageShelfRequest;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.sayurbox.backend.util.Constants.*;

@Service
public class StorageShelfService extends BaseService {

    @Autowired
    private InvStorageShelfDao invStorageShelfDao;

    @Autowired
    private InvCodeDescriptionDao invCodeDescriptionDao;

    @Autowired
    private OssService ossService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private RedisService redisService;


    private InvStorageShelf getStorageShelf(InvStorageShelf existShelf, StorageShelfRequest payload, WarehousesDto warehouse,
                                            InvWarehouseArea area,String createdBy){

        var storageCondition = invCodeDescriptionDao.findAllByType(Constants.STORAGE_CONDITION)
                .stream().filter(x -> x.getCode().equalsIgnoreCase(Constants.STORAGE_CONDITION_GOOD)).findAny().orElse(null);

        var storageStatus = invCodeDescriptionDao.findAllByType(Constants.STORAGE_USAGE_STATUS)
                .stream().filter(x -> x.getCode().equalsIgnoreCase(Constants.STORAGE_USAGE_STATUS_FREE)).findAny().orElse(null);

        var invStorageShelfSeqNumber = invStorageShelfDao.findTopBySequenceNumber();
        var lastSeqNumber = (Utilities.isNotBlank(invStorageShelfSeqNumber)? invStorageShelfSeqNumber.getSequenceNumber():0)+1;
        if(Utilities.isNotBlank(existShelf)){
            existShelf.setAisle(payload.getAisle());
            existShelf.setLevel(payload.getLevel());
            existShelf.setBin(payload.getBin());
            existShelf.setContainerCapacity(payload.getContainerCapacity());
            existShelf.setPalletCapacity(payload.getPalletCapacity());
            existShelf.setUseContainer(payload.getUseContainer());
            existShelf.setUsePallet(payload.getUsePallet());
            existShelf.setWarehouseCode(warehouse.getCode());
            existShelf.setWarehouseUuid(warehouse.getId());
            existShelf.setWarehouseName(warehouse.getName());
            existShelf.setUpdatedAt(Utilities.getCurrentDateTime());
            existShelf.setUpdatedBy(createdBy);

            if (Utilities.isNotBlank(area)) {
                existShelf.setAreaId(area.getId());
                existShelf.setAreaName(area.getAreaName());
            }

            return existShelf;
        }
        else{
            InvStorageShelf newShelf = new InvStorageShelf();
            newShelf.setActive(true);
            newShelf.setAisle(payload.getAisle());
            newShelf.setLevel(payload.getLevel());
            newShelf.setBin(payload.getBin());
            newShelf.setSequenceNumber(lastSeqNumber);
            newShelf.setContainerCapacity(payload.getContainerCapacity());
            newShelf.setPalletCapacity(payload.getPalletCapacity());
            newShelf.setUseContainer(payload.getUseContainer());
            newShelf.setUsePallet(payload.getUsePallet());
            if(storageCondition != null){
                newShelf.setStorageCondition(storageCondition.getCode());
            }
            if(storageStatus != null){
                newShelf.setUsageStatus(storageStatus.getCode());
            }
            newShelf.setWarehouseCode(warehouse.getCode());
            newShelf.setWarehouseUuid(warehouse.getId());
            newShelf.setWarehouseName(warehouse.getName());
            newShelf.setShelfCode(payload.getQrCode() ? payload.getCode() : null);
            newShelf.setCreatedAt(Utilities.getCurrentDateTime());
            newShelf.setCreatedBy(createdBy);
            if (Utilities.isNotBlank(area)) {
                newShelf.setAreaId(area.getId());
                newShelf.setAreaName(area.getAreaName());
            }
            return newShelf;
        }

    }


   public List<InvStorageShelfDto> submit(StorageShelfRequest payload, String createdBy){

       List<InvStorageShelfDto> result = null;
       if(Utilities.isNotBlank(payload)) {
           var areaId = Long.parseLong(Utilities.isNotBlank(payload.getAreaId().getValue())?payload.getAreaId().getValue():"0");
           logger.info("area id:{}",areaId);
           var warehouse = ossService.getWarehouse(payload.getWarehouseId().getValue());
           logger.info("warehouse:{}",Utilities.objToJsonString(warehouse));
           var area = inventoryService.getWarehouseAreaById(areaId);
           logger.info("area:{}",Utilities.objToJsonString(area));

           if(payload.getQrCode()){

              var existShelf = invStorageShelfDao.checkIsExist(payload.getCode());

              if(Utilities.isNotBlank(existShelf)){
                  existShelf = this.getStorageShelf(existShelf,payload,warehouse,area,createdBy);

                  var submitResult = invStorageShelfDao.save(existShelf);
                  result = getStorageShelfDto(submitResult);
              }
              else{
                  var newShelf = this.getStorageShelf(null,payload,warehouse,area,createdBy);

                  var submitResult = invStorageShelfDao.save(newShelf);
                  result = getStorageShelfDto(submitResult);
              }
           }
           else {
               var newShelf = this.getStorageShelf(null,payload,warehouse,area,createdBy);
               var submitResult = invStorageShelfDao.save(newShelf);
               result = getStorageShelfDto(submitResult);
           }
       }
      return result;
   }

   public List<InvStorageShelfDto> getStorageShelfDto(InvStorageShelf shelf){
       logger.info("shelf:{}",Utilities.objToJsonString(shelf));

        if(Utilities.isBlank(shelf))
            return null;


       List<InvStorageShelfDto> listDto = new ArrayList<>();
       InvStorageShelfDto itemDto = new InvStorageShelfDto();
       itemDto.setWarehouseCode(shelf.getWarehouseCode());
       itemDto.setWarehouseName(shelf.getWarehouseName());
       itemDto.setWarehouseUuid(shelf.getWarehouseUuid());
       itemDto.setAisle(shelf.getAisle());
       itemDto.setBin(shelf.getBin());
       itemDto.setStorageCondition(shelf.getStorageCondition());
       itemDto.setUsageStatus(shelf.getUsageStatus());
       itemDto.setContainerCapacity(shelf.getContainerCapacity());
       itemDto.setPalletCapacity(shelf.getPalletCapacity());
       itemDto.setLevel(shelf.getLevel());
       itemDto.setCode(shelf.getShelfCode());
       itemDto.setShelfCode(shelf.getShelfCode());
       itemDto.setUseContainer(shelf.getUseContainer());
       itemDto.setUsePallet(shelf.getUsePallet());
       itemDto.setPhoto(shelf.getPhoto());
       itemDto.setStorageType(Constants.STORAGE_TYPE_SHELF.toLowerCase());
       if(shelf.getAreaId() > 0){
           var area = inventoryService.getWarehouseAreaById(shelf.getAreaId());
           logger.info("area;{}",Utilities.objToJsonString(area));
           if(Utilities.isNotBlank(area))
               itemDto.setArea(area.getAreaName());
       }
       listDto.add(itemDto);

       return listDto;
   }

    public InvStorageShelfDto getShelfByCode(String code){
        var item = invStorageShelfDao.findByShelfCode(code);
        logger.info("result shelf:{}",item);
        if(Utilities.isNotBlank(item)) {
            return getStorageShelfDto(item).get(0);
        }else{
            return null;
        }
    }

    public List<ShelfSummariesDto> getShelfSummaries(String warehouseUuid, String search, Integer page) {
        if (Utilities.isBlank(warehouseUuid))
            return null;
        if (page < 1) {
            page = 1;
        }
        Pageable pagination = PageRequest.of(page-1, ASSETS_ROWS_PER_PAGE, Sort.by("updatedAt").descending());
        var shelfList = invStorageShelfDao.
                findByWarehouseUuidAndActiveTrueAndShelfCodeContaining(warehouseUuid, search, pagination);
        var shelfSummariesDtoList = this.getShelfSummariesDtoList(shelfList);

        return shelfSummariesDtoList;
    }

    public ShelfSummariesDto getShelfSummariesDetail(String shelfCode) {
        if (Utilities.isBlank(shelfCode))
            return null;

        var shelf = invStorageShelfDao.findByShelfCodeAndActiveTrue(shelfCode);

        var shelfSummariesDto = this.getShelfSummariesDto(shelf);
        return shelfSummariesDto;
    }

    public ShelfSummariesDto getShelfSummariesDetail(String shelfCode, String warehouseUuid) {
        if (Utilities.isBlank(shelfCode))
            return null;

        if(Utilities.isBlank(warehouseUuid)) {
            return null;
        }
        var shelf = invStorageShelfDao.findByShelfCodeAndWarehouseUuidAndActiveTrue(shelfCode, warehouseUuid);

        var shelfSummariesDto = this.getShelfSummariesDto(shelf);
        return shelfSummariesDto;
    }

    public ShelfSummariesDto getShelfSummariesDetail(Long shelfId) {
        if (Utilities.isBlank(shelfId))
            return null;

        var shelf = invStorageShelfDao.get(shelfId);
        if(Utilities.isBlank(shelf)) {
            return null;
        }

        var shelfSummariesDto = this.getShelfSummariesDto(shelf);
        return shelfSummariesDto;
    }

    public boolean deleteShelf(String shelfCode) {
        if (Utilities.isBlank(shelfCode))
            return false;

        var findedShelf = invStorageShelfDao.findByShelfCodeAndActiveTrue(shelfCode);
        if(Utilities.isBlank(findedShelf)){
            return false;
        }
        try {
            invStorageShelfDao.deleteShelfByShelfCode(shelfCode);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private List<ShelfSummariesDto> getShelfSummariesDtoList(List<InvStorageShelf> invStorageShelfList) {
        if(Utilities.isBlank(invStorageShelfList))
            return null;

        List<ShelfSummariesDto> shelfSummariesDtoList = new ArrayList<>();
        for(InvStorageShelf invStorageShelf: invStorageShelfList) {
            var shelfSummariesDto = this.getShelfSummariesDto(invStorageShelf);
            shelfSummariesDtoList.add(shelfSummariesDto);

        }
        return shelfSummariesDtoList;
    }

    private ShelfSummariesDto getShelfSummariesDto(InvStorageShelf shelf) {
        if(Utilities.isBlank(shelf))
            return null;
        var createdAt = shelf.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Integer age = Utilities.calculateAgeInMonthsBetweenTwoDates(createdAt, LocalDate.now());
        var shelfSummariesDto = new ShelfSummariesDto();
        shelfSummariesDto.setId(shelf.getId());
        shelfSummariesDto.setShelfCode(shelf.getShelfCode());
        shelfSummariesDto.setCode(shelf.getShelfCode());
        shelfSummariesDto.setStorageCondition(shelf.getStorageCondition());
        shelfSummariesDto.setUsageStatus(shelf.getUsageStatus());

        var warehouseUuid = Utilities.isNotBlank(shelf.getWarehouseUuid()) ? shelf.getWarehouseUuid(): "";
        var warehouseName = Utilities.isNotBlank(shelf.getWarehouseName()) ? shelf.getWarehouseName().toLowerCase(): "";
        if(Utilities.isNotBlank(shelf.getWarehouseCode())){
            warehouseName = warehouseName + "-" + shelf.getWarehouseCode();
        }
        var warehouse = new DropdownValueDto(StringUtils.capitalize(warehouseName), warehouseUuid);

        var areaId = Utilities.isNotBlank(shelf.getAreaId()) ? shelf.getAreaId().toString(): "";
        var areaName = Utilities.isNotBlank(shelf.getAreaName()) ? shelf.getAreaName() : "";

        var area = new DropdownValueDto(areaName, areaId);
        shelfSummariesDto.setId(shelf.getId());
        shelfSummariesDto.setWarehouse(warehouse);
        shelfSummariesDto.setArea(area);
        shelfSummariesDto.setLastUpdate(shelf.getUpdatedAt().getTime());
        shelfSummariesDto.setAge(age);
        shelfSummariesDto.setUseContainer(shelf.getUseContainer());
        shelfSummariesDto.setUsePallet(shelf.getUsePallet());
        return shelfSummariesDto;
    }

    public Long getTotalEntriesShelf(String warehouseUuid, String search) {
        if (Utilities.isBlank(warehouseUuid))
            return null;

        Long totalEntries = invStorageShelfDao.countByWarehouseUuidAndShelfCodeContainingAndActiveTrue(
                warehouseUuid, search);
        if(Utilities.isBlank(totalEntries))
            return null;

        return totalEntries;
    }

    public void updateShelfUsageStatus(List<Long> idList, String usageStatus) {
        try {
            invStorageShelfDao.updateUsageStatusByIdList(idList, usageStatus);
        } catch (Exception e) {
            throw e;
        }
    }
    private List<InvStorageShelfDto> getListShelfDto(List<InvStorageShelf> listShelf){

        if(Utilities.isBlank(listShelf))
            return null;

        List<InvStorageShelfDto> dtoList = new ArrayList<InvStorageShelfDto>();
        for (InvStorageShelf item: listShelf ){
            InvStorageShelfDto itemDto = new InvStorageShelfDto();
            itemDto.setCode(item.getShelfCode());
            itemDto.setShelfCode(item.getShelfCode());
            itemDto.setArea(item.getAreaName());
            itemDto.setUsageStatus(item.getUsageStatus());
            itemDto.setWarehouseCode(item.getWarehouseCode());
            itemDto.setWarehouseName(item.getWarehouseName());
            itemDto.setWarehouseUuid(item.getWarehouseUuid());
            itemDto.setLevel(item.getLevel());
            itemDto.setAisle(item.getAisle());
            itemDto.setBin(item.getBin());
            itemDto.setContainerCapacity(item.getContainerCapacity());
            itemDto.setPalletCapacity(item.getPalletCapacity());
            itemDto.setStorageCondition(item.getStorageCondition());
            itemDto.setCreatedAt(item.getCreatedAt());
            itemDto.setId(item.getId());
            dtoList.add(itemDto);
        }
        return dtoList;
    }

    private List<InvStorageShelf> getAllShelf(){
        var allItems = invStorageShelfDao.findAll();
        return allItems;
    }

    public Map<String, InvStorageShelf> getMapAllShelf(Boolean isCache){
        Map<String,InvStorageShelf> storageShelfMap = (Map<String,InvStorageShelf>)redisService.getValue(REDIS_KEY_STORAGE_SHELF);
        if(Utilities.isBlank(storageShelfMap) || Boolean.TRUE.equals(isCache)){
            var listPallet = this.getAllShelf();
            storageShelfMap = new HashMap<>();
            for(InvStorageShelf item :listPallet){
                storageShelfMap.put(item.getShelfCode().trim(),item);
            }
            redisService.setValue(REDIS_KEY_STORAGE_SHELF, storageShelfMap, ANHOUR_SESSION_TIMEOUT_MIN, TimeUnit.MINUTES);
        }
        return storageShelfMap;
    }

    public InvStorageShelf getShelfByCodeFromCache(String code){
        var shelfMaps = this.getMapAllShelf(false);
        if(Utilities.isNotBlank(shelfMaps)){
            var shelf = shelfMaps.get(code);
            return shelf;
        }
        else{
            return null;
        }
    }

    public void updateShelfToCache(List<InvStorageShelf> invStorageShelf){
        var palletMaps = this.getMapAllShelf(false);
        if(Utilities.isNotBlank(palletMaps)) {
            for (InvStorageShelf item : invStorageShelf) {
                var key = item.getShelfCode().trim();
                var pallet = palletMaps.get(key);
                if (Utilities.isBlank(pallet)) {
                    palletMaps.put(key, item);
                }
                else {
                    palletMaps.replace(key, item);
                }
            }
        }
        else{
            palletMaps = this.getMapAllShelf(true);
        }
        redisService.setValue(REDIS_KEY_STORAGE_SHELF, palletMaps, ANHOUR_SESSION_TIMEOUT_MIN, TimeUnit.MINUTES);
    }

    public List<InvStorageShelf> saveAll(List<InvStorageShelf> listShelf){
        return invStorageShelfDao.saveAll(listShelf);
    }

    public List<InvStorageShelf> getShelfByIdList(String warehouseUuid, List<Long> idList) {
        var result = invStorageShelfDao.findByWarehouseUuidAndIdIn(warehouseUuid, idList);
        return result;
    }



}
