package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.DropdownValueDto;
import com.sayurbox.backend.dto.InvStorageContainerDto;
import com.sayurbox.backend.dto.InvStoragePalletDto;
import com.sayurbox.backend.dto.PalletSummariesDto;
import com.sayurbox.backend.persistence.dao.InvBrandTypeDao;
import com.sayurbox.backend.persistence.dao.InvCodeDescriptionDao;
import com.sayurbox.backend.persistence.dao.InvStoragePalletDao;
import com.sayurbox.backend.persistence.domain.InvStorageContainer;
import com.sayurbox.backend.persistence.domain.InvStoragePallet;
import com.sayurbox.backend.persistence.projection.PalletBrand;
import com.sayurbox.backend.request.StoragePalletRequest;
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
public class StoragePalletService extends BaseService {

    @Autowired
    private InvStoragePalletDao invStoragePalletDao;

    @Autowired
    private InvBrandTypeDao invBrandTypeDao;

    @Autowired
    private InvCodeDescriptionDao invCodeDescriptionDao;

    @Autowired
    private OssService ossService;

    @Autowired
    private RedisService redisService;


    public List<InvStoragePalletDto> submit(StoragePalletRequest payload, String createdBy) throws InterruptedException {

        if(Utilities.isBlank(payload))
            return null;

        var warehouse = ossService.getWarehouse(payload.getWarehouseId().getValue());

        if(Utilities.isBlank(warehouse))
            return null;

        var invBrandType = invBrandTypeDao.findByTypeCodeAndStorageType(payload.getType().getValue(),
                Constants.STORAGE_PALLET_TYPE);

        if(Utilities.isBlank(invBrandType))
            return null;

        var storageCondition = invCodeDescriptionDao.findAllByType(Constants.STORAGE_CONDITION)
                .stream().filter(x -> x.getCode().
                        equalsIgnoreCase(Constants.STORAGE_CONDITION_GOOD)).
                        findAny().orElse(null);

        var storageStatus = invCodeDescriptionDao.
                findAllByType(Constants.STORAGE_USAGE_STATUS)
                .stream().filter(x -> x.getCode().
                        equalsIgnoreCase(Constants.STORAGE_USAGE_STATUS_FREE)).
                        findAny().
                        orElse(null);

        var qty = payload.getQty();

        var brandPrefixCode = invBrandType.getPrefixCode();

        List<InvStoragePallet> storagePalletList = new ArrayList<>();

        while (qty > 0) {

            InvStoragePallet newStoragePallet = new InvStoragePallet();
            newStoragePallet.setBrandTypeId(invBrandType.getId());
            newStoragePallet.setPrefixCode(brandPrefixCode);
            newStoragePallet.setPalletCode(brandPrefixCode);
            if(storageStatus != null){
                newStoragePallet.setUsageStatus(storageStatus.getCode());
            }
            if(storageCondition != null){
                newStoragePallet.setStorageCondition(storageCondition.getCode());
            }
            newStoragePallet.setWarehouseCode(warehouse.getCode());
            newStoragePallet.setWarehouseName(warehouse.getName());
            newStoragePallet.setWarehouseUuid(warehouse.getId());
            newStoragePallet.setCreatedAt(Utilities.getCurrentDateTime());
            newStoragePallet.setCreatedBy(createdBy);
            storagePalletList.add(newStoragePallet);
            qty--;
        }

        var submitResult = invStoragePalletDao.saveAll(storagePalletList);
        List<InvStoragePalletDto> result = new ArrayList<>();
        result = getListPalletDto(submitResult);


        return result;

    }

    private List<InvStoragePalletDto> getListPalletDto(List<InvStoragePallet> listPallet){

        if(Utilities.isBlank(listPallet))
            return null;

        List<InvStoragePalletDto> dtoList = new ArrayList<InvStoragePalletDto>();
        for (InvStoragePallet item: listPallet ){
            InvStoragePalletDto itemDto = new InvStoragePalletDto();
            itemDto.setPalletCode(item.getPalletCode());
            itemDto.setCode(item.getPalletCode());
            itemDto.setCondition(item.getStorageCondition());
            itemDto.setStatus(item.getUsageStatus());
            itemDto.setWarehouseCode(item.getWarehouseCode());
            itemDto.setWarehouseName(item.getWarehouseName());
            itemDto.setWarehouseUuid(item.getWarehouseUuid());
            itemDto.setCreatedAt(item.getCreatedAt());
            itemDto.setId(item.getId());
            dtoList.add(itemDto);
        }
        return dtoList;
    }

    public List<PalletSummariesDto> getPalletSummaries(String warehouseUuid, String search, Integer page){

        if (Utilities.isBlank(warehouseUuid))
            return null;

        if (page < 1) {
            page = 1;
        }

        var palletBrandList = invStoragePalletDao.
                findPalletByWarehouseUuidAndLikeContainerCodeJoinBrandType(
                        warehouseUuid,
                        search,
                        ASSETS_ROWS_PER_PAGE ,
                (page-1)*ASSETS_ROWS_PER_PAGE);

        var palletSummariesDtoList = this.getPalletSummariesDtoList(palletBrandList);
        return palletSummariesDtoList;

    }

    public PalletSummariesDto getPalletSummariesDetail(String palletCode) {
        if (Utilities.isBlank(palletCode))
            return null;

        var palletBrand = invStoragePalletDao.findOnePalletByPalletCode(palletCode);
        var palletSummariesDto = this.getPalletSummariesDto(palletBrand);
        return palletSummariesDto;
    }

    public PalletSummariesDto getPalletSummariesDetail(String palletCode, String warehouseUuid) {
        if (Utilities.isBlank(palletCode))
            return null;
        if(Utilities.isBlank(warehouseUuid)) {
            return null;
        }
        var palletBrand = invStoragePalletDao.findOnePalletByPalletCodeAndWarehouseUuid(palletCode,
                warehouseUuid);
        var palletSummariesDto = this.getPalletSummariesDto(palletBrand);
        return palletSummariesDto;
    }

    public boolean deletePallet(String palletCode) {
        if (Utilities.isBlank(palletCode))
            return false;

        var findedPallet = invStoragePalletDao.findOnePalletByPalletCode(palletCode);
        if(Utilities.isBlank(findedPallet)){
            return false;
        }

        try {
            invStoragePalletDao.deletePalletByPalletCode(palletCode);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updatePalletUsageStatus(List<Long> idList, String usageStatus) {
        try {
            invStoragePalletDao.updateUsageStatusByIdList(idList, usageStatus);
        } catch (Exception e){
            invStoragePalletDao.updateUsageStatusByIdList(idList, usageStatus);
        }
    }

    private List<PalletSummariesDto> getPalletSummariesDtoList(List<PalletBrand> palletBrandList) {
        if(Utilities.isBlank(palletBrandList))
            return null;

        List<PalletSummariesDto> palletSummariesDtoList = new ArrayList<>();
        for(PalletBrand palletBrand: palletBrandList) {
            palletSummariesDtoList.add(getPalletSummariesDto(palletBrand));

        }
        return palletSummariesDtoList;
    }

    private PalletSummariesDto getPalletSummariesDto(PalletBrand palletBrand) {
        if (Utilities.isBlank(palletBrand))
            return null;

        var typeName = Utilities.isNotBlank(palletBrand.getTypeName()) ? palletBrand.getTypeName().toLowerCase(): "";
        var typeCode = Utilities.isNotBlank(palletBrand.getTypeCode()) ? palletBrand.getTypeCode(): "";

        var type = new DropdownValueDto(StringUtils.capitalize(typeName), typeCode);
        var createdDate = palletBrand.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Integer age = Utilities.calculateAgeInMonthsBetweenTwoDates(createdDate, LocalDate.now());
        var palletSummaries = new PalletSummariesDto();
        palletSummaries.setId(palletBrand.getId());
        palletSummaries.setPalletCode(palletBrand.getPalletCode());
        palletSummaries.setCode(palletBrand.getPalletCode());
        palletSummaries.setStorageCondition(palletBrand.getStorageCondition());
        palletSummaries.setUsageStatus(palletBrand.getUsageStatus());
        palletSummaries.setStorageType(Constants.STORAGE_TYPE_PALLET.toLowerCase());
        palletSummaries.setType(type);
        palletSummaries.setPhoto(palletBrand.getPhoto());
        palletSummaries.setLastUpdate(palletBrand.getUpdatedAt().getTime());
        palletSummaries.setAge(age);


        return palletSummaries;
    }

    public Long getTotalEntriesPallet(String warehouseUuid, String search) {
        if (Utilities.isBlank(warehouseUuid))
            return null;

        Long totalEntries = invStoragePalletDao.
                countByWarehouseUuidAndPalletCodeContainingAndActiveTrue(warehouseUuid, search);
        if(Utilities.isBlank(totalEntries))
            return null;

        return totalEntries;
    }

    private List<InvStoragePallet> getAllPallet(){
        var allItems = invStoragePalletDao.findAll();
        return allItems;
    }

    public Map<String, InvStoragePallet> getMapAllPallet(Boolean isCache){
        Map<String,InvStoragePallet> storagePalletMap = (Map<String,InvStoragePallet>)redisService.getValue(Constants.REDIS_KEY_STORAGE_PALLET);
        if(Utilities.isBlank(storagePalletMap) || Boolean.TRUE.equals(isCache)){
            var listPallet = this.getAllPallet();
            storagePalletMap = new HashMap<>();
            for(InvStoragePallet item :listPallet){
                storagePalletMap.put(item.getPalletCode().trim(),item);
            }
            redisService.setValue(REDIS_KEY_STORAGE_PALLET, storagePalletMap, ANHOUR_SESSION_TIMEOUT_MIN, TimeUnit.MINUTES);
        }
        return storagePalletMap;
    }

    public InvStoragePallet getPalletByCodeFromCache(String code){
        var palletMaps = this.getMapAllPallet(false);
        if(Utilities.isNotBlank(palletMaps)){
            var pallet = palletMaps.get(code);
            return pallet;
        }
        else{
            return null;
        }
    }

    public void updatePalletToCache(List<InvStoragePallet> invStoragePallets){
        var palletMaps = this.getMapAllPallet(false);
        if(Utilities.isNotBlank(palletMaps)) {
            for (InvStoragePallet item : invStoragePallets) {
                var key = item.getPalletCode().trim();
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
            palletMaps = this.getMapAllPallet(true);
        }
        redisService.setValue(REDIS_KEY_STORAGE_PALLET, palletMaps, ANHOUR_SESSION_TIMEOUT_MIN, TimeUnit.MINUTES);
    }

    public List<InvStoragePallet> saveAll(List<InvStoragePallet> listPallet){
        return invStoragePalletDao.saveAll(listPallet);
    }

    public List<InvStoragePallet> getPalletByIdList(String warehouseUuid, List<Long> idList) {
        var result = invStoragePalletDao.findByWarehouseUuidAndIdIn(warehouseUuid, idList);
        return result;
    }
}
