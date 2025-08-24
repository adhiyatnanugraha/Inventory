package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.persistence.projection.*;
import com.sayurbox.backend.persistence.repository.InvStagingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvStagingDao {

	@Autowired
	private InvStagingRepository repository;

	public InvStaging get(Long id) {
		Optional<InvStaging> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvStaging save(InvStaging obj) {
		return repository.save(obj);
	}
	public List<InvStaging> saveList(List<InvStaging> listObj) {
		 return repository.saveAll(listObj);
	}
	public void delete(InvStaging obj) {
		repository.delete(obj);
	}

	public void deleteAll(List<InvStaging> listObj) {
		repository.deleteAll(listObj);
	}

	public List<InvStaging> findAll() {
		return repository.findAll();
	}

	public List<InvStaging> getDetailsByJob(InvStagingJob job) {
		return repository.findAllByInvStagingJob(job);
	}

	public List<PoSkuCodeStaging> getDistinctWmsPoSkuCode(Long jobId) {
		return repository.distinctStagingByJobSheet(jobId);
	}

	public List<InvStagUnfinishedSKU> getUnfinishedStocktakeSKU(String userName) {
		return repository.getUnfinishedEntryStocktakeSKU(userName);
	}

	public List<InvStagUnfinishedInfo> getUnfinishedStocktakeInfo(String userName) {
		return repository.getUnfinishedEntryStocktakeInfo(userName);
	}

	public List<InvStagUnfinishedView> getUnfinishedStocktakeView(String userName) {
		return repository.getUnfinishedEntryStocktakeView(userName);
	}

	public List<WeightValidation> getWeightValidations(InvStagingJob job) {
		return repository.getWeightValidations(job.getId());
	}

	public List<WeightValidation> getWeightValidationsRepack(InvStagingJob job) {
		return repository.getWeightValidationsRepack(job.getId());
	}
}
