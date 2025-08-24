package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvSyncHistoryDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface InvSyncHistoryDetailRepository extends JpaRepository<InvSyncHistoryDetail, Long>, JpaSpecificationExecutor<InvSyncHistoryDetail>  {
    List<InvSyncHistoryDetail> findAllByHistoryIdAndCreatedAtBetween(Long historyId,Date startTime, Date endTime);
    List<InvSyncHistoryDetail> findAllByHistoryId(Long historyId);
}
