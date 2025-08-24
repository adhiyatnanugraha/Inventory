package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import com.sayurbox.backend.persistence.projection.InvHistory;
import com.sayurbox.backend.persistence.projection.InvItemHistory;
import com.sayurbox.backend.persistence.repository.InvInventoryHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvInventoryHistoryDao {

	@Autowired
	private InvInventoryHistoryRepository repository;

	public InvInventoryHistory get(Long id) {
		Optional<InvInventoryHistory> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvInventoryHistory save(InvInventoryHistory obj) {
		return repository.save(obj);
	}

	public void delete(InvInventoryHistory obj) {
		repository.delete(obj);
	}

	public List<InvInventoryHistory> findAll() {
		return repository.findAll();
	}

	public List<InvHistory> findAllByWmsPoSkuCode(List<String> listPoSkuCode, Long stagingJobId){
		return repository.findHistoryByWmsPoSkuCode(listPoSkuCode,stagingJobId);
	}

	public List<InvInventoryHistory> findByCodeTransactionAndWmsPoSkuCodeIn(String codeTransaction,List<String> wmsPoSkuCode){
		return repository.findByCodeTransactionAndWmsPoSkuCodeIn(codeTransaction,wmsPoSkuCode);
	}
	public List<InvInventoryHistory> findByCodeTransactionAndWmsPoSkuCode(String codeTransaction,String wmsPoSkuCode){
		return repository.findByCodeTransactionAndWmsPoSkuCode(codeTransaction,wmsPoSkuCode);
	}

	public List<InvInventoryHistory> saveAll(List<InvInventoryHistory> listObj) {
		return repository.saveAll(listObj);
	}

	public List<InvHistory> findHistoryByStagingJobId(Long stagingJobId){
		return repository.findHistoryByStagingJobId(stagingJobId);
	}

	public List<InvItemHistory> findHistoryByWmsPoSkuCodeAndStagingJobId(String wmsPoSkuCode, Long stagingJobId){
		return repository.findHistoryByWmsPoSkuCodeAndStagingJobId(wmsPoSkuCode,stagingJobId);
	}
}
