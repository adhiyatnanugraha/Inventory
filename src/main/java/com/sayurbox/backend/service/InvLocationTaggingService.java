package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.dao.*;
import com.sayurbox.backend.persistence.domain.*;
import com.sayurbox.backend.persistence.projection.PoBySkuId;
import com.sayurbox.backend.persistence.projection.RowValidationInvSummaries;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.sayurbox.backend.util.Constants.*;

@Service
@Slf4j
public class InvLocationTaggingService extends BaseService {

    @Autowired
    private InvLocationTaggingDao invLocationTaggingDao;

    public void saveAllInvLocationTagging(){
        List<InvLocationTagging> listLocationTagging = new ArrayList<>();
        invLocationTaggingDao.saveAll(listLocationTagging);
    }

    public void saveAll(List<InvLocationTagging> paramList){

        invLocationTaggingDao.saveAll(paramList);
    }

}
