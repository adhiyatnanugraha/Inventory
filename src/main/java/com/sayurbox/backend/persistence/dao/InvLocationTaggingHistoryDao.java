package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvLocationTaggingHistory;
import com.sayurbox.backend.persistence.projection.LocationTaggingHistory;
import com.sayurbox.backend.persistence.repository.InvLocationTaggingHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class InvLocationTaggingHistoryDao {

    @Autowired
    private InvLocationTaggingHistoryRepository repository;

    public InvLocationTaggingHistory save(InvLocationTaggingHistory invLocationTaggingHistory) {
        return repository.save(invLocationTaggingHistory);
    }

    public List<LocationTaggingHistory> findMovementScanHistorySummaries(String warehouseUuid,
                                                                         String codeTransaction,
                                                                         Pageable pageable) {
        return repository.findMovementScanHistorySummaries(warehouseUuid, codeTransaction, pageable);
    }

    public Long countByWarehouseUuidAndCodeTransaction(String warehouseUuid, String codeTransaction) {
        return repository.countByWarehouseUuidAndCodeTransaction(warehouseUuid, codeTransaction);
    }

}
