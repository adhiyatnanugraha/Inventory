package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvLocationTaggingHistory;
import com.sayurbox.backend.persistence.projection.LocationTaggingHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Repository
@Transactional
public interface InvLocationTaggingHistoryRepository extends JpaRepository<InvLocationTaggingHistory, Long>,
        JpaSpecificationExecutor<InvLocationTaggingHistory> {


    @Query(value = "SELECT ilth.id as id, isjl.id as stagingJobLocationId,\n" +
            "       ilth.warehouse_uuid as warehouseUuid, isjl.transaction_number as transactionNumber,\n" +
            "       isjl.total_pallet as totalPallet, isjl.total_container as totalContainer,\n" +
            "       json_extract(isjl.area, '$.source') as areaSource,\n" +
            "       json_extract(isjl.area, '$.destination') as areaDestination, \n" +
            "       ilth.updated_at as updatedAt, ilth.updated_by as updatedBy\n" +
            "FROM inv_location_tagging_history ilth \n" +
            "JOIN inv_staging_job_location isjl on ilth.staging_job_location_id = isjl.id\n" +
            "WHERE ilth.code_transaction = :codeTransaction and isjl.transaction_status = 'completed' and \n" +
            "ilth.warehouse_uuid = :warehouseUuid ",
            nativeQuery = true)
    List<LocationTaggingHistory> findMovementScanHistorySummaries(@Param("warehouseUuid") String warehouseUuid,
                                                                  @Param("codeTransaction") String codeTransaction,
                                                                  Pageable pageable);

    Long countByWarehouseUuidAndCodeTransaction(String warehouseUuid, String codeTransaction);


}
