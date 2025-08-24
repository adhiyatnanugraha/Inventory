package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvStorageContainer;
import com.sayurbox.backend.persistence.domain.InvStoragePallet;
import com.sayurbox.backend.persistence.projection.ContainerBrand;
import com.sayurbox.backend.persistence.projection.PalletBrand;
import com.sayurbox.backend.persistence.repository.InvStoragePalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvStoragePalletDao {

    @Autowired
    private InvStoragePalletRepository repository;

    public InvStoragePallet get(Long id) {
        Optional<InvStoragePallet> opt = repository.findById(id);
        return opt.orElse(null);
    }

    public InvStoragePallet save(InvStoragePallet obj) {
        var result = repository.save(obj);
        if(result != null)
        repository.refresh(result);

        return result;
    }

    public List<InvStoragePallet> saveAll(List<InvStoragePallet> obj) {
      var result =  repository.saveAll(obj);
      if(result != null) {
          for(InvStoragePallet item :result){
              repository.refresh(item);
          }
      }

      return result;
    }

    public List<InvStoragePallet> findAll() {
        return repository.findAll();
    }

    public List<InvStoragePallet> findByIdGreaterThanEqualAndIdLessThanEqual(Long firstId, Long lastId)
    {
        return repository.findByIdGreaterThanEqualAndIdLessThanEqual(firstId,lastId);
    }

    public List<PalletBrand> findPalletByWarehouseUuidAndLikeContainerCodeJoinBrandType(
            String warehouseUuid,
            String palletCode,
            Integer limit,
            Integer offset) {
        return repository.findPalletByWarehouseUuidJoinBrandType(warehouseUuid, palletCode, limit, offset);
    }

    public PalletBrand findOnePalletByPalletCode(String palletCode) {
        return repository.findOnePalletByPalletCode(palletCode);
    }
    public PalletBrand findOnePalletByPalletCodeAndWarehouseUuid(String palletCode, String warehouseUuid) {
        return repository.findOnePalletByPalletCodeAndWarehouseUuid(palletCode, warehouseUuid);
    }

    public Long countByWarehouseUuidAndPalletCodeContainingAndActiveTrue(String warehouseUuid, String palletCode){
        return repository.countByWarehouseUuidAndPalletCodeContainingAndActiveTrue(warehouseUuid, palletCode);
    }

    public void deletePalletByPalletCode(String palletCode) {
        repository.softDeleteByPalletCode(palletCode);
    }

    public Long countByWarehouseUuidAAndStorageConditionAndActiveTrue(String warehouseUuid, String storageCondition){
        return repository.countByWarehouseUuidAndStorageConditionAndActiveTrue(warehouseUuid, storageCondition);
    }
    public Long countByWarehouseUuidAndUsageStatusAndActiveTrue(String warehouseUuid, String usageStatus){
        return repository.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid, usageStatus);
    }

    public void updateUsageStatusByIdList(List<Long> idList, String usageStatus) {
        repository.updateUsageStatusByIdList(idList, usageStatus);
    }

    public List<InvStoragePallet> findByWarehouseUuidAndIdIn(String warehouseUuid, List<Long> idList) {
        return repository.findByWarehouseUuidAndIdIn(warehouseUuid, idList);
    }
}
