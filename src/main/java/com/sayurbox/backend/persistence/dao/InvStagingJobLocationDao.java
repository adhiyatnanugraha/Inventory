package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvStagingJobLocation;
import com.sayurbox.backend.persistence.repository.InvStagingJobLocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvStagingJobLocationDao {
    @Autowired
    private InvStagingJobLocationRepository repository;

    public InvStagingJobLocation saveStagingJobLocation(InvStagingJobLocation job) {
        var result = repository.save(job);
        return result;
    }
    public InvStagingJobLocation findById(Long id) {
        Optional<InvStagingJobLocation> resultOpt = repository.findById(id);
        return resultOpt.orElse(null);
    }

    public List<InvStagingJobLocation> findByWarehouseUuidAndTransactionStatusAndCodeTransactionAndIsActiveTrue (
            String warehouseUuid, String transactionStatus, String codeTransaction, Pageable page){

        return repository.findByWarehouseUuidAndTransactionStatusAndCodeTransactionAndIsActiveTrue(
                warehouseUuid, transactionStatus, codeTransaction, page);
    }

    public Long countByWarehouseUuidAndCodeTransaction(String warehouseUuid, String codeTransaction, String transactionStatus) {
        return repository.countByWarehouseUuidAndCodeTransaction(warehouseUuid, codeTransaction, transactionStatus);
    }

    public void softDeleteById(Long id) {
        repository.softDeleteById(id);
    }
}
