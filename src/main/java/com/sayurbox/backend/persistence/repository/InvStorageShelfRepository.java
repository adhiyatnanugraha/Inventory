package com.sayurbox.backend.persistence.repository;



import com.sayurbox.backend.persistence.domain.InvStoragePallet;
import com.sayurbox.backend.persistence.domain.InvStorageShelf;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public interface InvStorageShelfRepository extends JpaRepository<InvStorageShelf, Long>, JpaSpecificationExecutor<InvStorageShelf>, InvStorageShelfRepositoryCustom {

    Optional<InvStorageShelf> findByShelfCode(String shelfCode);
    InvStorageShelf findTopByActiveTrueOrderBySequenceNumberDesc();

    List<InvStorageShelf> findByWarehouseUuidAndActiveTrueAndShelfCodeContaining(String warehouseUuid, String shelfCode, Pageable pageable);

    Optional<InvStorageShelf> findByShelfCodeAndActiveTrue(String shelfCode);

    Optional<InvStorageShelf> findByShelfCodeAndWarehouseUuidAndActiveTrue(String shelfCode, String warehouseUuid);

    Long countByWarehouseUuidAndShelfCodeContainingAndActiveTrue(String warehouseUuid, String shelfCode);

    @Query(value = "update inv_storage_shelf s set s.is_active=false where s.shelf_code = :shelfCode", nativeQuery = true)
    @Modifying
    void softDeleteByPalletCode(@Param("shelfCode") String shelfCode);

    Long countByWarehouseUuidAndStorageConditionAndActiveTrue(String warehouseUuid, String storageCondition);
    Long countByWarehouseUuidAndUsageStatusAndActiveTrue(String warehouseUuid, String usageStatus);

    @Query(value = "UPDATE inv_storage_shelf s SET s.usage_status = :usageStatus WHERE s.id IN (:idList);" , nativeQuery = true)
    @Modifying
    void updateUsageStatusByIdList(@Param("idList") List<Long> idList, @Param("usageStatus") String usageStatus);

    List<InvStorageShelf> findByWarehouseUuidAndIdIn(String warehouseUuid, List<Long> idList);
}
