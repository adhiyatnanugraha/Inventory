package com.sayurbox.backend.persistence.dao;


import com.sayurbox.backend.persistence.domain.InvTargetMovementScan;
import com.sayurbox.backend.persistence.repository.InvTargetMovementScanRepository;
import com.sayurbox.backend.util.Utilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public class InvTargetMovementScanDao {

    @Autowired
    private InvTargetMovementScanRepository repository;

    public List<InvTargetMovementScan> saveAll(List<InvTargetMovementScan> invTargetMovementScanList) {
        return repository.saveAll(invTargetMovementScanList);

    }

    public List<InvTargetMovementScan> findByWarehouseUuidAndTargetDateAndIsActiveTrue(String warehouseUuid, Date targetDate, Pageable pageable) {

        return repository.findAllByWarehouseAndTargetDateAndIsActiveTrue(warehouseUuid, targetDate, pageable);
    }



    public InvTargetMovementScan get(String warehouseUuid, String skuUuid, Date targetDate, Long areaSource, Long areaDestination) {
        return repository.getByWarehouseAndSkuUuidAndTargetDateAndAreaSourceAndAreaDestinationAndIsActiveTrue(
                warehouseUuid, skuUuid, targetDate,areaSource,areaDestination);

    }

    public Long getTotalEntriesTargetMovementScan(String warehouseUuid, Date targetDate) {
        return repository.countByWarehouseAndTargetDateAndIsActiveTrue(warehouseUuid, targetDate);
    }

    public List<InvTargetMovementScan> findAllByWarehouseAndTargetDateAndIsActiveTrue(String warehouse, Date targetDate){
        return repository.findAllByWarehouseAndTargetDateAndIsActiveTrue(warehouse, targetDate);
    }

    public InvTargetMovementScan getById(Long id){
        return repository.findById(id).orElse(null);
    }
}
