package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.persistence.repository.InvStagingJobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.sayurbox.backend.util.Constants.*;

@Repository
public class InvStagingJobDao {
	public static final Sort ID_DESC_SORT = Sort.by(Sort.Order.desc("id"));

	@Autowired
	private InvStagingJobRepository repository;

	public InvStagingJob get(Long id) {
		Optional<InvStagingJob> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvStagingJob get(Long id, String codeTransaction) {
		return repository.getByIdAndCodeTransaction(id, codeTransaction);
	}

	public InvStagingJob save(InvStagingJob obj) {
		return repository.save(obj);
	}

	public List<InvStagingJob> findAll() {
		return repository.findAll();
	}

	public List<InvStagingJob> getUnfinishedEntries(String email, String codeTransaction, Date startTime, Date resetTime) {
		Pageable pageable = PageRequest.of(0, 1, ID_DESC_SORT);

		return repository.findAllByCreatedByAndCodeTransactionAndStatusAndCreatedAtBetween(email,
				codeTransaction, 0, startTime, resetTime, pageable);
	}

	public List<InvStagingJob> getUnfinishedEntriesStockTake(String email, Date startTime, Date resetTime) {
		return getUnfinishedEntries(email, CODE_TRANSACTION_STOCK_TAKE, startTime, resetTime);
	}

	public List<InvStagingJob> getUnfinishedEntriesOutbound(String email, Date startTime, Date resetTime) {
		return getUnfinishedEntries(email, CODE_TRANSACTION_OUTBOUND, startTime, resetTime);
	}

	public List<InvStagingJob> getUnfinishedEntriesStockTransfer(String email, Date startTime, Date resetTime) {
		return getUnfinishedEntries(email, CODE_TRANSACTION_STOCK_TRANSFER, startTime, resetTime);
	}

	public List<InvStagingJob> getUnfinishedEntriesWaste(String email, Date startTime, Date resetTime) {
		return getUnfinishedEntries(email, CODE_TRANSACTION_WASTE, startTime, resetTime);
	}

	public List<InvStagingJob> getUnfinishedEntriesRepack(String email, Date startTime, Date resetTime) {
		return getUnfinishedEntries(email, CODE_TRANSACTION_REPACK, startTime, resetTime);
	}

	public List<InvStagingJob> getUnfinishedEntriesStockMovement(String email, Date startTime, Date resetTime) {
		return getUnfinishedEntries(email, CODE_TRANSACTION_STOCK_MOVEMENT, startTime, resetTime);
	}
	public List<InvStagingJob> getUnfinishedEntriesInbound(String email, Date startTime, Date resetTime) {
		return getUnfinishedEntries(email, CODE_TRANSACTION_INBOUND, startTime, resetTime);
	}
	public Integer getCountUnfinishedEntriesStockTake(String email, Date startTime, Date resetTime) {
		return getCountUnfinishedEntries(email, CODE_TRANSACTION_STOCK_TAKE, startTime, resetTime);
	}

	public Integer getCountUnfinishedEntriesOutbound(String email, Date startTime, Date resetTime) {
		return getCountUnfinishedEntries(email, CODE_TRANSACTION_OUTBOUND, startTime, resetTime);
	}
	public Integer getCountUnfinishedEntriesInbound(String email, Date startTime, Date resetTime) {
		return getCountUnfinishedEntries(email, CODE_TRANSACTION_INBOUND, startTime, resetTime);
	}
	public Integer getCountUnfinishedEntries(String email, String codeTransaction, Date startTime, Date resetTime) {
		return repository.countByCreatedByAndCodeTransactionAndStatusAndCreatedAtBetween(email,
				codeTransaction, 0, startTime, resetTime);
	}

	public void delete(InvStagingJob obj) {
		repository.delete(obj);
	}

	public void deleteAll(List<InvStagingJob> listObj) {
		repository.deleteAll(listObj);
	}

	public List<InvStagingJob> findAllByCreatedByAndCodeTransactionAndCreatedAtBetween(String createdBy, String codeTransaction, Date startTime, Date endTime){
		return repository.findAllByCreatedByAndCodeTransactionAndCreatedAtBetween(createdBy,codeTransaction,startTime,endTime);
	}
}
