package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvTargetMovementScan;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.Date;
import java.util.List;


@Repository
@Transactional
public interface InvTargetMovementScanRepository extends JpaRepository<InvTargetMovementScan, Long>, JpaSpecificationExecutor<InvTargetMovementScan> {

    List<InvTargetMovementScan> findAllByWarehouseAndTargetDateAndIsActiveTrue(String warehouseUuid, Date targetDate, Pageable pageable);

    InvTargetMovementScan getByWarehouseAndSkuUuidAndTargetDateAndAreaSourceAndAreaDestinationAndIsActiveTrue(
            String warehouse, String skuUuid, Date targetDate, Long areaSource, Long areaDestination);

    Long countByWarehouseAndTargetDateAndIsActiveTrue(String warehouseUuid, Date targetDate);

    List<InvTargetMovementScan> findAllByWarehouseAndTargetDateAndIsActiveTrue(String warehouse, Date targetDate);
}
