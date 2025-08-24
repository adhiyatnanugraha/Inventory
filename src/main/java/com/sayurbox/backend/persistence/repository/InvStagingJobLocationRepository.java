package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStagingJobLocation;
import org.springframework.data.domain.Pageable;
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
public interface InvStagingJobLocationRepository extends JpaRepository<InvStagingJobLocation, Long>,
        JpaSpecificationExecutor<InvStagingJobLocation> {


    List<InvStagingJobLocation> findByWarehouseUuidAndTransactionStatusAndCodeTransactionAndIsActiveTrue(
            String warehouseUuid, String transactionStatus, String codeTransaction, Pageable pageable);

    @Query("select count(s) from InvStagingJobLocation s " +
            "where s.warehouseUuid = :warehouseUuid and " +
            "s.codeTransaction = :codeTransaction and " +
            "s.transactionStatus = :transactionStatus and " +
            "s.isActive = true")
    Long countByWarehouseUuidAndCodeTransaction(@Param("warehouseUuid") String warehouseUuid,
                                                @Param("codeTransaction") String codeTransaction,
                                                @Param("transactionStatus") String transactionStatus);

    @Query(value = "UPDATE inv_staging_job_location s SET is_active = false WHERE s.id = :jobId", nativeQuery = true)
    @Modifying
    void softDeleteById(@Param("jobId") Long jobId);
}
