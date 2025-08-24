package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStorageContainer;
import com.sayurbox.backend.persistence.domain.InvStoragePallet;
import com.sayurbox.backend.persistence.projection.ContainerBrand;
import com.sayurbox.backend.persistence.projection.PalletBrand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Repository
@Transactional
public interface InvStoragePalletRepository extends JpaRepository<InvStoragePallet, Long>, InvStoragePalletRepositoryCustom{

    List<InvStoragePallet> findByIdGreaterThanEqualAndIdLessThanEqual(Long firstRows, Long lastRows);

    @Query(value = "SELECT p.id as id, \n" +
            "p.pallet_code as palletCode,\n" +
            "p.storage_condition as storageCondition,\n" +
            "p.usage_status as usageStatus,\n" +
            "b.type_code as typeCode,\n" +
            "b.type_name as typeName,\n" +
            "p.updated_at as updatedAt,\n" +
            "p.created_at as createdAt \n" +
            "FROM inv_storage_pallet p " +
            "JOIN inv_brand_type b ON p.brand_type_id = b.id \n" +
            "WHERE p.warehouse_uuid = :warehouseUuid \n" +
            "AND p.pallet_code LIKE %:palletCode% \n" +
            "AND p.is_active = true ORDER BY p.updated_at DESC \n" +
            "LIMIT :limit OFFSET :offset ", nativeQuery = true)
    List<PalletBrand> findPalletByWarehouseUuidJoinBrandType(@Param("warehouseUuid") String warehouseUuid,
                                                                @Param("palletCode") String palletCode,
                                                                @Param("limit") Integer limit,
                                                                @Param("offset") Integer offset);


    @Query(value = "SELECT p.id as id, \n" +
            "p.pallet_code as palletCode,\n" +
            "p.storage_condition as storageCondition,\n" +
            "p.usage_status as usageStatus,\n" +
            "b.type_code as typeCode,\n" +
            "b.type_name as typeName,\n" +
            "p.updated_at as updatedAt,\n" +
            "p.created_at as createdAt \n" +
            "FROM inv_storage_pallet p " +
            "JOIN inv_brand_type b ON p.brand_type_id = b.id \n" +
            "WHERE p.pallet_code = :palletCode \n" +
            "AND p.is_active = true", nativeQuery = true)
    PalletBrand findOnePalletByPalletCode(@Param("palletCode") String palletCode);

    @Query(value = "SELECT p.id as id, \n" +
            "p.pallet_code as palletCode,\n" +
            "p.storage_condition as storageCondition,\n" +
            "p.usage_status as usageStatus,\n" +
            "b.type_code as typeCode,\n" +
            "b.type_name as typeName,\n" +
            "p.updated_at as updatedAt,\n" +
            "p.created_at as createdAt \n" +
            "FROM inv_storage_pallet p " +
            "JOIN inv_brand_type b ON p.brand_type_id = b.id \n" +
            "WHERE p.pallet_code = :palletCode \n" +
            "AND p.warehouse_uuid = :warehouseUuid \n" +
            "AND p.is_active = true", nativeQuery = true)
    PalletBrand findOnePalletByPalletCodeAndWarehouseUuid(@Param("palletCode") String palletCode,
                                                          @Param("warehouseUuid") String warehouseUuid);

    Long countByWarehouseUuidAndPalletCodeContainingAndActiveTrue(String warehouseUuid, String palletCode);

    @Query(value = "update inv_storage_pallet p set p.is_active=false where p.pallet_code = :palletCode", nativeQuery = true)
    @Modifying
    void softDeleteByPalletCode(@Param("palletCode") String palletCode);

    Long countByWarehouseUuidAndStorageConditionAndActiveTrue(String warehouseUuid, String storageCondition);
    Long countByWarehouseUuidAndUsageStatusAndActiveTrue(String warehouseUuid, String usageStatus);


    @Query(value = "UPDATE inv_storage_pallet p SET p.usage_status = :usageStatus WHERE p.id IN (:idList);" , nativeQuery = true)
    @Modifying
    void updateUsageStatusByIdList(@Param("idList") List<Long> idList, @Param("usageStatus") String usageStatus);

    List<InvStoragePallet> findByWarehouseUuidAndIdIn(String warehouseUuid, List<Long> idList);
}
