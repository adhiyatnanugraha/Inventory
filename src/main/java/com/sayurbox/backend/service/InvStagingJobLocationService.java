package com.sayurbox.backend.service;

import com.sayurbox.backend.persistence.dao.InvLocationTaggingDao;
import com.sayurbox.backend.persistence.dao.InvLocationTaggingHistoryDao;
import com.sayurbox.backend.persistence.dao.InvStagingJobLocationDao;
import com.sayurbox.backend.persistence.dao.InvStagingLocationDao;
import com.sayurbox.backend.persistence.domain.InvLocationTagging;
import com.sayurbox.backend.persistence.domain.InvLocationTaggingHistory;
import com.sayurbox.backend.persistence.domain.InvStagingJobLocation;
import com.sayurbox.backend.persistence.domain.InvStagingLocation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class InvStagingJobLocationService extends BaseService {

    @Autowired
    private InvStagingJobLocationDao invStagingJobLocationDao;

    @Autowired
    private InvStagingLocationDao invStagingLocationDao;

    @Autowired
    private InvLocationTaggingHistoryDao invLocationTaggingHistoryDao;

    public InvStagingJobLocation saveStagingJobLocation(InvStagingJobLocation param){
       return invStagingJobLocationDao.saveStagingJobLocation(param);
    }

    public List<InvStagingLocation> saveStagingLocation(List<InvStagingLocation> param){
        return invStagingLocationDao.saveAll(param);
    }

    public InvLocationTaggingHistory saveLocationTaggingHistory(InvLocationTaggingHistory param){
        return invLocationTaggingHistoryDao.save(param);
    }

}
