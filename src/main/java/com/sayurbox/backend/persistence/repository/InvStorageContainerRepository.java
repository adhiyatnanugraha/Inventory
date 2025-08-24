package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvBrandType;
import com.sayurbox.backend.persistence.domain.InvStorageContainer;
import com.sayurbox.backend.persistence.projection.ContainerBrand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public interface InvStorageContainerRepository extends JpaRepository<InvStorageContainer, Long>, JpaSpecificationExecutor<InvBrandType>, InvStorageContainerRepositoryCustom {

    InvStorageContainer findTopByBrandTypeAndActiveTrueOrderBySequenceNumberDesc(Long brandType);
    List<InvStorageContainer> findByUsageStatus(String status);
    InvStorageContainer findByContainerCode(String code);
    List<InvStorageContainer> findByContainerCodeIn(List<String> codes);
    List<InvStorageContainer> findByIdGreaterThanEqualAndIdLessThanEqual(Long firstRows, Long lastRows);
    Long countByWarehouseUuidAndContainerCodeContainingAndActiveTrue(String warehouseUuid, String containerCode);

    @Query(value = "SELECT c.id as id, \n" +
            "c.container_code as containerCode,\n" +
            "c.storage_condition as storageCondition,\n" +
            "c.usage_status as usageStatus,\n" +
            "b.brand_code as brandCode,\n" +
            "b.brand_name as brandName,\n" +
            "b.type_code as typeCode,\n" +
            "b.type_name as typeName,\n" +
            "b.color_code as colorCode,\n" +
            "b.photo as photo,\n" +
            "b.color as color,\n" +
            "b.size_code as sizeCode,\n" +
            "b.size as size,\n" +
            "c.updated_at as updatedAt,\n" +
            "c.created_at as createdAt, \n" +
            "c.lid_container as lidContainer\n" +
            "FROM inv_storage_container c " +
            "JOIN inv_brand_type b ON c.brand_type_id = b.id \n" +
            "WHERE c.warehouse_uuid = :warehouseUuid \n" +
            "AND c.container_code LIKE %:containerCode% \n" +
            "AND c.is_active = true ORDER BY c.updated_at DESC \n" +
            "LIMIT :limit OFFSET :offset ", nativeQuery = true)
    List<ContainerBrand> findContainerByWarehouseUuidJoinBrandType(@Param("warehouseUuid") String warehouseUuid,
                                                                   @Param("containerCode") String containerCode,
                                                                   @Param("limit") Integer limit,
                                                                   @Param("offset") Integer offset);

    @Query(value = "SELECT c.id as id, \n" +
            "c.container_code as containerCode,\n" +
            "c.storage_condition as storageCondition,\n" +
            "c.usage_status as usageStatus,\n" +
            "b.brand_code as brandCode,\n" +
            "b.brand_name as brandName,\n" +
            "b.type_code as typeCode,\n" +
            "b.type_name as typeName,\n" +
            "b.color_code as colorCode,\n" +
            "b.photo as photo,\n" +
            "b.color as color,\n" +
            "b.size_code as sizeCode,\n" +
            "b.size as size,\n" +
            "c.updated_at as updatedAt,\n" +
            "c.created_at as createdAt, \n" +
            "c.lid_container as lidContainer\n" +
            "FROM inv_storage_container c " +
            "JOIN inv_brand_type b ON c.brand_type_id = b.id \n" +
            "WHERE c.container_code = :containerCode \n " +
            "AND c.is_active = true", nativeQuery = true)
    ContainerBrand findOneContainerByContainerCode(@Param("containerCode") String containerCode);


    @Query(value = "SELECT c.id as id, \n" +
            "c.container_code as containerCode,\n" +
            "c.storage_condition as storageCondition,\n" +
            "c.usage_status as usageStatus,\n" +
            "b.brand_code as brandCode,\n" +
            "b.brand_name as brandName,\n" +
            "b.type_code as typeCode,\n" +
            "b.type_name as typeName,\n" +
            "b.color_code as colorCode,\n" +
            "b.photo as photo,\n" +
            "b.color as color,\n" +
            "b.size_code as sizeCode,\n" +
            "b.size as size,\n" +
            "c.updated_at as updatedAt,\n" +
            "c.created_at as createdAt, \n" +
            "c.lid_container as lidContainer\n" +
            "FROM inv_storage_container c " +
            "JOIN inv_brand_type b ON c.brand_type_id = b.id \n" +
            "WHERE c.container_code = :containerCode \n " +
            "AND c.warehouse_uuid = :warehouseUuid \n" +
            "AND c.is_active = true", nativeQuery = true)
    ContainerBrand findOneContainerByContainerCodeAndWarehouseUuid(@Param("containerCode") String containerCode,
                                                                   @Param("warehouseUuid") String warehouseUuid);

    @Query(value = "update inv_storage_container c set c.is_active=false where c.container_code = :containerCode", nativeQuery = true)
    @Modifying
    void softDeleteByContainerCode(@Param("containerCode") String containerCode);

    Long countByWarehouseUuidAndStorageConditionAndActiveTrue(String warehouseUuid, String storageCondition);

    Long countByWarehouseUuidAndUsageStatusAndActiveTrue(String warehouseUuid, String usageStatus);


    @Query(value = "UPDATE inv_storage_container c SET c.usage_status = :usageStatus WHERE id IN (:idList);" , nativeQuery = true)
    @Modifying
    void updateUsageStatusByIdList( @Param("idList") List<Long> idList, @Param("usageStatus") String usageStatus);


    List<InvStorageContainer> findByWarehouseUuidAndIdIn(String warehouseUuid, List<Long> idList);
}
