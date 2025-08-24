package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvSyncHistoryDetail;
import com.sayurbox.backend.persistence.repository.InvSyncHistoryDetailRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public class InvSyncHistoryDetailDao {
	public static final Sort ID_DESC_SORT = Sort.by(Sort.Order.desc("id"));

	@Autowired
	private InvSyncHistoryDetailRepository repository;

	public List<InvSyncHistoryDetail> findAll() {
		return repository.findAll();
	}

	public InvSyncHistoryDetail save(InvSyncHistoryDetail obj) {
		return repository.save(obj);
	}

	public List<InvSyncHistoryDetail> save(List<InvSyncHistoryDetail> listObj) {
		return repository.saveAll(listObj);
	}

	public List<InvSyncHistoryDetail> findAllByCreatedAtBetween(Long id,Date startDate, Date endDate){
		return repository.findAllByHistoryIdAndCreatedAtBetween(id,startDate, endDate);
	}

	public List<InvSyncHistoryDetail> findAllByHistoryId(Long historyId	) {
		return repository.findAllByHistoryId(historyId);
	}
}
