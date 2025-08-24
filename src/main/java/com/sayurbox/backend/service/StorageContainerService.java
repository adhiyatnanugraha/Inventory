package com.sayurbox.backend.service;


import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.InvBrandTypeDao;
import com.sayurbox.backend.persistence.dao.InvCodeDescriptionDao;
import com.sayurbox.backend.persistence.dao.InvStorageContainerDao;
import com.sayurbox.backend.persistence.domain.InvBrandType;
import com.sayurbox.backend.persistence.domain.InvCodeDescription;
import com.sayurbox.backend.persistence.domain.InvStorageContainer;
import com.sayurbox.backend.persistence.projection.ContainerBrand;
import com.sayurbox.backend.request.StorageContainerRequest;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.sayurbox.backend.util.Constants.*;

@Service
public class StorageContainerService extends BaseService {
    @Autowired
    private InvBrandTypeDao invBrandTypeDao;

    @Autowired
    private InvStorageContainerDao invStorageContainerDao;

    @Autowired
    private InvCodeDescriptionDao invCodeDescriptionDao;

    @Autowired
    private OssService ossService;

    @Autowired
    private RedisService redisService;


    public List<InvStorageContainer>findListContainerCode(List<String> containerCode){
       var result = invStorageContainerDao.findByContainerCodeIn(containerCode);
       return result;
    }

   public List<InvStorageContainerDto> submit(StorageContainerRequest payload, String createdBy) {

       List<InvStorageContainerDto> result = new ArrayList<>();
       if(Utilities.isNotBlank(payload)) {
           var storageCondition = invCodeDescriptionDao.findAllByType(Constants.STORAGE_CONDITION)
                   .stream().filter(x -> x.getCode().equalsIgnoreCase(Constants.STORAGE_CONDITION_GOOD)).findAny().orElse(null);

           var storageStatus = invCodeDescriptionDao.findAllByType(Constants.STORAGE_USAGE_STATUS)
                   .stream().filter(x -> x.getCode().equalsIgnoreCase(Constants.STORAGE_USAGE_STATUS_FREE)).findAny().orElse(null);

           var warehouse = ossService.getWarehouse(payload.getWarehouseId().getValue());

           InvBrandType invBrandType = null;
           var qty = payload.getQty();

           if(Boolean.FALSE.equals(payload.getTemporaryContainer())){
               var brand = payload.getBrand().getValue();
               var type = payload.getType().getValue();
               var color = payload.getColor().getValue();
               var size = payload.getSize().getValue();

              invBrandType = invBrandTypeDao.findByBrandCodeAndTypeCodeAndColorCodeAndSizeCode(brand,type,color,size);

           }
           else{
               var brand = Constants.STORAGE_BRANDCODE;
               var type = Constants.STORAGE_BRANDTYPE;

               invBrandType = invBrandTypeDao.findByBrandCodeAndTypeCodeAndColorCodeAndSizeCode(brand,type,null,null);
           }

           if(Utilities.isNotBlank(invBrandType)) {

               var brandPrefixCode = invBrandType.getPrefixCode();

               List<InvStorageContainer> storageContainerList = new ArrayList<>();
               while (qty > 0) {

                   InvStorageContainer newStorageContainer = new InvStorageContainer();
                   newStorageContainer.setBrandType(invBrandType.getId());
                   newStorageContainer.setPrefixCode(brandPrefixCode);
                   if(storageStatus != null){
                       newStorageContainer.setUsageStatus(storageStatus.getCode());
                   }
                   if(storageCondition != null) {
                       newStorageContainer.setStorageCondition(storageCondition.getCode());
                   }
                   newStorageContainer.setWarehouseCode(warehouse.getCode());
                   newStorageContainer.setWarehouseName(warehouse.getName());
                   newStorageContainer.setWarehouseUuid(warehouse.getId());
                   newStorageContainer.setCreatedAt(Utilities.getCurrentDateTime());
                   newStorageContainer.setCreatedBy(createdBy);
                   newStorageContainer.setLidContainer(payload.getLidContainer());

                   storageContainerList.add(newStorageContainer);

                   qty--;
               }

                var submitResult = invStorageContainerDao.saveAll(storageContainerList);

                result = this.getListContainerDto(submitResult);

           }
       }

       return result;
   }

   private InvStorageContainerDto getContainerDto(InvStorageContainer item){
       InvStorageContainerDto itemDto = new InvStorageContainerDto();
       itemDto.setId(item.getId());
       itemDto.setCode(item.getContainerCode());
       itemDto.setContainerCode(item.getContainerCode());
       itemDto.setStorageCondition(item.getStorageCondition());
       itemDto.setUsageStatus(item.getUsageStatus());
       itemDto.setWarehouseCode(item.getWarehouseCode());
       itemDto.setWarehouseName(item.getWarehouseName());
       itemDto.setWarehouseUuid(item.getWarehouseUuid());
       itemDto.setLidContainer(item.getLidContainer());
       itemDto.setStorageType(Constants.STORAGE_TYPE_CONTAINER.toLowerCase());
       itemDto.setCreatedAt(item.getCreatedAt());
       return itemDto;
   }



   private List<InvStorageContainerDto> getListContainerDto(List<InvStorageContainer> listContainer){

       if(Utilities.isBlank(listContainer))
           return null;

       List<InvStorageContainerDto> dtolist = new ArrayList<>();
       for (InvStorageContainer item: listContainer ){
           InvStorageContainerDto itemDto = getContainerDto(item);
           dtolist.add(itemDto);
       }
       return dtolist;
   }

   public List<InvStorageContainer> saveAll(List<InvStorageContainer> listContainer){
       return invStorageContainerDao.saveAll(listContainer);
   }


    public List<InvStorageContainer> getAllContainerRaw(){
        var allItems = invStorageContainerDao.findAll();
        return allItems;
    }


   public Map<String,InvStorageContainer> getMapAllContainer(Boolean isCache){
       Map<String,InvStorageContainer> storageContainerMap = (Map<String,InvStorageContainer>)redisService.getValue(Constants.REDIS_KEY_STORAGE_CONTAINER);
       if(Utilities.isBlank(storageContainerMap) || Boolean.TRUE.equals(isCache)){
           var listContainer = this.getAllContainerRaw();
           storageContainerMap = new HashMap<>();
           for(InvStorageContainer item :listContainer){
               storageContainerMap.put(item.getContainerCode().trim(),item);
           }
           redisService.setValue(REDIS_KEY_STORAGE_CONTAINER, storageContainerMap, ANHOUR_SESSION_TIMEOUT_MIN, TimeUnit.MINUTES);
       }
       return storageContainerMap;
   }

    public InvStorageContainer getContainerByCodeFromCache(String code){
        var containerMaps = this.getMapAllContainer(false);
        if(Utilities.isNotBlank(containerMaps)){
            var container = containerMaps.get(code);
            return container;
        }
        else{
          return null;
        }
    }

    public void updateContainerToCache(List<InvStorageContainer> invStorageContainers){
        var containerMaps = this.getMapAllContainer(false);
        if(Utilities.isNotBlank(containerMaps)) {
            for (InvStorageContainer item : invStorageContainers) {
                var key = item.getContainerCode().trim();
                var container = containerMaps.get(key);
                if (Utilities.isBlank(container)) {
                    containerMaps.put(key, item);
                }
                else {
                    containerMaps.replace(key, item);
                }
            }
        }
        else{
            containerMaps = this.getMapAllContainer(true);
        }
        redisService.setValue(REDIS_KEY_STORAGE_CONTAINER, containerMaps, ANHOUR_SESSION_TIMEOUT_MIN, TimeUnit.MINUTES);
    }


    public InvStorageContainerDto getPrintContainer(Long start, Long end){
        var items = invStorageContainerDao.findByIdGreaterThanEqualAndIdLessThanEqual(start,end);
        if(Utilities.isNotBlank(items)) {

            return null;
        }else{
            return null;
        }
    }


    public List<InvStorageContainerDto> getAllFreeContainer(){
        var status = getUsageStatus(Constants.STORAGE_USAGE_STATUS,Constants.STORAGE_USAGE_STATUS_FREE);
        if(Utilities.isNotBlank(status)) {
            var allItems = invStorageContainerDao.findByContainerStatus(status.getCode());
            return this.getListContainerDto(allItems);
        }
        else
            return null;

    }

    public InvCodeDescription getUsageStatus(String status, String type){
        var storageStatus = invCodeDescriptionDao.findAllByType(status)
                .stream().filter(x -> x.getCode().toLowerCase().equals(type)).findAny().orElse(null);

        return storageStatus;
    }

    public List<ContainerSummariesDto> getContainerSummaries(String warehouseUuid, String search, Integer page){
       if (Utilities.isBlank(warehouseUuid))
           return null;
       if (page < 1) {
           page = 1;
       }
       var containerBrandList = invStorageContainerDao.
               findContainerByWarehouseUuidAndLikeContainerCodeJoinBrandType(
                       warehouseUuid,
                       search,
                       ASSETS_ROWS_PER_PAGE ,
                       (page-1)*ASSETS_ROWS_PER_PAGE);

       var containerSummariesDtoList = this.getContainerSummariesDtoList(containerBrandList);

       return containerSummariesDtoList;
    }

    public List<InvStorageContainer> getContainerByIdListAndWarehouse(String warehouseUuid, List<Long> containerIdList) {
       var containerList = invStorageContainerDao.findByWarehouseUuidAndIdIn(warehouseUuid, containerIdList);
       if(Utilities.isBlank(containerList)) {
           return null;
       }
       return containerList;
    }

    public ContainerSummariesDto getContainerSummariesDetail(String code){
        var item = invStorageContainerDao.findOneContainerByContainerCode(code);
        if(Utilities.isNotBlank(item)) {
            return getContainerSummariesDto(item);
        }else{
            return null;
        }
    }

    public ContainerSummariesDto getContainerSummariesDetail(String code, String warehouseUuid) {
        var item = invStorageContainerDao.findOneContainerByContainerCodeAndWarehouseUuid(code,warehouseUuid);
        if(Utilities.isNotBlank(item)) {
            return getContainerSummariesDto(item);
        }else{
            return null;
        }
    }

    public boolean deleteContainer(String containerCode) {
        if (Utilities.isBlank(containerCode))
            return false;

        var findedContainer = invStorageContainerDao.findOneContainerByContainerCode(containerCode);
        if(Utilities.isBlank(findedContainer)){
            return false;
        }
        try {
            invStorageContainerDao.softDeleteByContainerCode(containerCode);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updateContainerUsageStatus(List<Long> idList, String usageStatus) {
       try {
           invStorageContainerDao.updateUsageStatusByIdList(idList, usageStatus);
       } catch (Exception e){
           throw e;
       }
    }


    private List<ContainerSummariesDto> getContainerSummariesDtoList(List<ContainerBrand> containerBrandList) {
        if(Utilities.isBlank(containerBrandList))
            return null;

        List<ContainerSummariesDto> containerSummariesDtoList = new ArrayList<>();
        for(ContainerBrand containerBrand: containerBrandList) {
            containerSummariesDtoList.add(getContainerSummariesDto(containerBrand));

        }
        return containerSummariesDtoList;
    }

    private ContainerSummariesDto getContainerSummariesDto(ContainerBrand containerBrand) {
       if(Utilities.isBlank(containerBrand)){
           return null;
       }

        Boolean temporary = containerBrand.getBrandCode().equals(Constants.STORAGE_BRANDCODE) ? true: false;

        String brandName = Utilities.isNotBlank(containerBrand.getBrandName()) ?
                containerBrand.getBrandName().toLowerCase() : "";
        String typeName = Utilities.isNotBlank(containerBrand.getTypeName()) ?
                containerBrand.getTypeName().toLowerCase(): "";
        String colorName = Utilities.isNotBlank(containerBrand.getColor()) ?
                containerBrand.getColor().toLowerCase(): "";
        String sizeName  = Utilities.isNotBlank(containerBrand.getSize()) ?
                containerBrand.getSize().toLowerCase(): "";

        String brandCode = Utilities.isNotBlank(containerBrand.getBrandCode()) ?
                containerBrand.getBrandCode(): "";
        String typeCode = Utilities.isNotBlank(containerBrand.getTypeCode()) ?
                containerBrand.getTypeCode(): "";
        String colorCode = Utilities.isNotBlank(containerBrand.getColorCode()) ?
                containerBrand.getColorCode(): "";
        String sizeCode  = Utilities.isNotBlank(containerBrand.getSizeCode()) ?
                containerBrand.getSizeCode(): "";

        LocalDate createdDate = containerBrand.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Integer age = Utilities.calculateAgeInMonthsBetweenTwoDates(createdDate, LocalDate.now());
        DropdownValueDto brand = new DropdownValueDto(
                StringUtils.capitalize(brandName),brandCode);
        DropdownValueDto type = new DropdownValueDto(
                StringUtils.capitalize(typeName), typeCode);
        DropdownValueDto color = new DropdownValueDto(
                StringUtils.capitalize(colorName),colorCode);
        DropdownValueDto size = new DropdownValueDto(
                StringUtils.capitalize(sizeName),sizeCode);

        var containerSummaries = new ContainerSummariesDto();
        containerSummaries.setId(containerBrand.getId());
        containerSummaries.setContainerCode(containerBrand.getContainerCode());
        containerSummaries.setCode(containerBrand.getContainerCode());
        containerSummaries.setStorageCondition(containerBrand.getStorageCondition());
        containerSummaries.setUsageStatus(containerBrand.getUsageStatus());
        containerSummaries.setLastUpdate(containerBrand.getUpdatedAt().getTime());
        containerSummaries.setBrand(brand);
        containerSummaries.setType(type);
        containerSummaries.setColor(color);
        containerSummaries.setSize(size);
        containerSummaries.setAge(age);
        containerSummaries.setPhoto(containerBrand.getPhoto());
        containerSummaries.setTemporary(temporary);
        containerSummaries.setLidContainer(containerBrand.getLidContainer());
        containerSummaries.setStorageType(Constants.STORAGE_TYPE_CONTAINER.toLowerCase());

        return containerSummaries;
    }

    public Long getTotalEntriesContainer(String warehouseUuid, String search) {
        if (Utilities.isBlank(warehouseUuid))
            return null;

        Long totalEntries = invStorageContainerDao.
                countByWarehouseUuidAndContainerCodeContainingAndActiveTrue(warehouseUuid, search);
        if(Utilities.isBlank(totalEntries))
            return null;

        return totalEntries;
    }




}
