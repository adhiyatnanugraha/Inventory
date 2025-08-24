package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvSyncHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface InvSyncHistoryRepository extends JpaRepository<InvSyncHistory, Long>, JpaSpecificationExecutor<InvSyncHistory>  {
    InvSyncHistory findTopByOrderByUpdatedAtDesc();
    List<InvSyncHistory> findAllByWarehouseAndCreatedAtBetweenOrderByIdDesc(String warehouse,Date startTime, Date endTime);
    List<InvSyncHistory> findTop10ByWarehouseOrderByIdDesc(String warehouse);
}
