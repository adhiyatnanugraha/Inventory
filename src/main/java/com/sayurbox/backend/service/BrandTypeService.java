package com.sayurbox.backend.service;


import com.sayurbox.backend.dto.InvBrandColorDto;
import com.sayurbox.backend.dto.InvBrandNameDto;
import com.sayurbox.backend.dto.InvBrandSizeDto;
import com.sayurbox.backend.dto.InvBrandTypeDto;
import com.sayurbox.backend.persistence.dao.InvBrandTypeDao;
import com.sayurbox.backend.persistence.projection.Brand;
import com.sayurbox.backend.persistence.projection.BrandColor;
import com.sayurbox.backend.persistence.projection.BrandSize;
import com.sayurbox.backend.persistence.projection.BrandType;
import com.sayurbox.backend.util.Utilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.sayurbox.backend.util.Constants.STORAGE_PALLET_TYPE;
import static com.sayurbox.backend.util.Constants.STORAGE_TYPE_CONTAINER;

@Service
public class BrandTypeService extends BaseService {
    @Autowired
    private InvBrandTypeDao invBrandTypeDao;


   public List<InvBrandNameDto> getAllBrandName(){

       Map<String,InvBrandNameDto> brandNameMap = new HashMap<>();
       var result = invBrandTypeDao.findDistinctByBrandCodeOrderByBrandNameAsc(STORAGE_TYPE_CONTAINER);

       if(Utilities.isBlank(result))
           return Collections.emptyList();

       for(Brand item:result){
           if(Utilities.isBlank(brandNameMap.get(item.getBrandCode()))){
               InvBrandNameDto brand = new InvBrandNameDto(item.getBrandName(),item.getBrandCode());
               brandNameMap.put(item.getBrandCode(),brand);
           }
       }

       return new ArrayList<>(brandNameMap.values());
   }

    public List<InvBrandTypeDto> getAllContainerBrandType(String brandCode){

       if(Utilities.isBlank(brandCode))
           return Collections.emptyList();

        Map<String,InvBrandTypeDto> brandTypeMap = new HashMap<>();
        var result = invBrandTypeDao.findDistinctBrandTypeByBrandCode(brandCode);

        if(Utilities.isBlank(result))
            return Collections.emptyList();

        for(BrandType item:result){
            if(Utilities.isBlank(brandTypeMap.get(item.getTypeCode()))){
                String typeCode = item.getTypeCode();
                InvBrandTypeDto brand = new InvBrandTypeDto(item.getTypeName(),typeCode);
                brandTypeMap.put(typeCode,brand);
            }
        }

        return new ArrayList<>(brandTypeMap.values());
    }

    public List<InvBrandColorDto> getAllBrandColor(String brandCode,String typeCode){

        if(Utilities.isBlank(brandCode))
            return Collections.emptyList();

        if(Utilities.isBlank(typeCode))
            return Collections.emptyList();

        Map<String,InvBrandColorDto> brandColorMap = new HashMap<>();
        var result = invBrandTypeDao.findDistinctByBrandCodeAndTypeCodeOrderByColorNameAsc(brandCode,typeCode);

        if(Utilities.isBlank(result))
            return Collections.emptyList();

        for(BrandColor item:result){
            if(Utilities.isBlank(brandColorMap.get(item.getColorCode()))){
                String colorCode = item.getColorCode();
                InvBrandColorDto brand = new InvBrandColorDto(item.getColor(),colorCode);
                brandColorMap.put(colorCode,brand);
            }
        }

        return new ArrayList<>(brandColorMap.values());
    }

    public List<InvBrandSizeDto> getAllBrandSize(String brandCode,String typeCode,String colorCode){

        if(Utilities.isBlank(brandCode))
            return Collections.emptyList();

        if(Utilities.isBlank(typeCode))
            return Collections.emptyList();

        if(Utilities.isBlank(colorCode))
            return Collections.emptyList();

        Map<String,InvBrandSizeDto> brandSizeMap = new HashMap<>();
        var result = invBrandTypeDao.findDistinctByBrandCodeAndTypeCodeAndColorCodeOrderBySizeAsc(brandCode,typeCode,colorCode);

        if(Utilities.isBlank(result))
            return Collections.emptyList();

        for(BrandSize item:result){
            if(Utilities.isBlank(brandSizeMap.get(item.getSizeCode()))){
                String sizeCode = item.getSizeCode();
                InvBrandSizeDto brand = new InvBrandSizeDto(item.getSize(),sizeCode);
                brandSizeMap.put(sizeCode,brand);
            }
        }

        return new ArrayList<>(brandSizeMap.values());
    }

    public List<InvBrandTypeDto> getAllPalletBrandType() {
       Map<String, InvBrandTypeDto> brandTypeMap = new HashMap<>();
       var result = invBrandTypeDao.findDistinctByStorageType(STORAGE_PALLET_TYPE);
       if(Utilities.isBlank(result))
            return Collections.emptyList();

       for(BrandType item: result) {
           if(Utilities.isBlank(brandTypeMap.get(item.getTypeCode()))){
               String typeCode = item.getTypeCode();
               InvBrandTypeDto brandType = new InvBrandTypeDto(item.getTypeName(), typeCode);
               brandTypeMap.put(typeCode, brandType);
           }
       }
       return new ArrayList<>(brandTypeMap.values());
    }

}
