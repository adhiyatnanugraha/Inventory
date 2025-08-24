package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvStagingLocation;
import com.sayurbox.backend.persistence.projection.StagingLocation;
import com.sayurbox.backend.persistence.repository.InvStagingLocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class InvStagingLocationDao {
    @Autowired
    private InvStagingLocationRepository repository;

    public List<InvStagingLocation> saveAll(List<InvStagingLocation> stagingLocationList){
        var result = repository.saveAll(stagingLocationList);
        return result;
    }

    public Long deleteByJobId(Long jobId){
        return repository.deleteByJobId(jobId);
    }

    public List<InvStagingLocation> removeByJobId(Long jobId){
        return repository.removeByJobId(jobId);
    }

    public List<StagingLocation> getSourceStagingLocationByJobId(Long jobId) {
        return repository.getSourceStagingLocationByJobId(jobId);
    }

    public List<StagingLocation> getDestinationStagingLocationByJobId(Long jobId) {
        return repository.getDestinationStagingLocationByJobId(jobId);
    }

    public void softDeleteStagingLocationByJobId(Long jobId){
        repository.softDeleteStagingLocationByJobId(jobId);
    }
}
