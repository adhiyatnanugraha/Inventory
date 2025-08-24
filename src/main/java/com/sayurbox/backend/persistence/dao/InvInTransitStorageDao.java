package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvInTransitStorage;
import com.sayurbox.backend.persistence.repository.InvInTransitStorageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class InvInTransitStorageDao{
    @Autowired
    private InvInTransitStorageRepository repository;

    public List<InvInTransitStorage> saveAll(List<InvInTransitStorage> invInTransitStorageList) {
        return repository.saveAll(invInTransitStorageList);
    }

    public List<InvInTransitStorage> findByStagingJobLocationId(Long stagingJobLocationId) {
        return repository.findAllByStagingJobLocationIdAndIsActiveTrue(stagingJobLocationId);
    }
}
