package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvSyncHistory;
import com.sayurbox.backend.persistence.repository.InvSyncHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class InvSyncHistoryDao {
	public static final Sort ID_DESC_SORT = Sort.by(Sort.Order.desc("id"));

	@Autowired
	private InvSyncHistoryRepository repository;

	public List<InvSyncHistory> findAll() {
		return repository.findAll();
	}

	public InvSyncHistory save(InvSyncHistory obj) {
		return repository.save(obj);
	}

	public List<InvSyncHistory> save(List<InvSyncHistory> listObj) {
		return repository.saveAll(listObj);
	}

	public Optional<InvSyncHistory> findById(Long id) {
		return repository.findById(id);
	}

	public List<InvSyncHistory> findAllByCreatedAtBetweenOrderByIdDesc(String warehouse,Date startDate, Date endDate) {
		return repository.findAllByWarehouseAndCreatedAtBetweenOrderByIdDesc(warehouse,startDate, endDate);
	}
	public InvSyncHistory findByLatestUpdatedAt() {
		return repository.findTopByOrderByUpdatedAtDesc();
	}

	public List<InvSyncHistory> findByWarehouse(String warehouse) {
		return repository.findTop10ByWarehouseOrderByIdDesc(warehouse);
	}
}
