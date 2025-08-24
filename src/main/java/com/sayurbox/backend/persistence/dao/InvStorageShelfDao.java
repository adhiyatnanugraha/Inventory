package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvStoragePallet;
import com.sayurbox.backend.persistence.domain.InvStorageShelf;
import com.sayurbox.backend.persistence.repository.InvStorageShelfRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvStorageShelfDao {

	@Autowired
	private InvStorageShelfRepository repository;

	public InvStorageShelf get(Long id) {
		Optional<InvStorageShelf> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvStorageShelf save(InvStorageShelf obj) {
		var result = repository.save(obj);
		if(result != null)
			repository.refresh(result);
		return result;
	}

	public List<InvStorageShelf> saveAll(List<InvStorageShelf> obj) {
		var result = repository.saveAll(obj);
		if(result != null){
			for(InvStorageShelf item :result){
				repository.refresh(item);
			}
		}
		return result;
	}

	public List<InvStorageShelf> findAll() {
		return repository.findAll();
	}

	public InvStorageShelf checkIsExist(String shelfCode) {
		Optional<InvStorageShelf> result =  repository.findByShelfCode(shelfCode);
		return result.orElse(null);
	}

	public InvStorageShelf findTopBySequenceNumber() {
		return repository.findTopByActiveTrueOrderBySequenceNumberDesc();
	}

	public InvStorageShelf findByShelfCode(String code) {
		var result =  repository.findTopByActiveTrueOrderBySequenceNumberDesc();
		return result;
	}

	public List<InvStorageShelf> findByWarehouseUuidAndActiveTrueAndShelfCodeContaining(
			String warehouseUuid, String shelfCode, Pageable pageable){
		return repository.findByWarehouseUuidAndActiveTrueAndShelfCodeContaining(warehouseUuid, shelfCode, pageable);
	}

	public InvStorageShelf findByShelfCodeAndActiveTrue(String shelfCode){
		Optional<InvStorageShelf> result =  repository.findByShelfCodeAndActiveTrue(shelfCode);
		return result.orElse(null);
	}

	public InvStorageShelf findByShelfCodeAndWarehouseUuidAndActiveTrue(String shelfCode, String warehouseUuid){
		Optional<InvStorageShelf> result =  repository.findByShelfCodeAndWarehouseUuidAndActiveTrue(shelfCode, warehouseUuid);
		return result.orElse(null);
	}

	public Long countByWarehouseUuidAndShelfCodeContainingAndActiveTrue(String warehouseUuid, String shelfCode) {
		return repository.countByWarehouseUuidAndShelfCodeContainingAndActiveTrue(warehouseUuid, shelfCode);
	}

	public void deleteShelfByShelfCode(String shelfCode) {
		repository.softDeleteByPalletCode(shelfCode);
	}

	public Long countByWarehouseUuidAAndStorageConditionAndActiveTrue(String warehouseUuid, String storageCondition){
		return repository.countByWarehouseUuidAndStorageConditionAndActiveTrue(warehouseUuid, storageCondition);
	}
	public Long countByWarehouseUuidAndUsageStatusAndActiveTrue(String warehouseUuid, String usageStatus){
		return repository.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid, usageStatus);
	}

	public void updateUsageStatusByIdList(List<Long> idList, String usageStatus) {
		repository.updateUsageStatusByIdList(idList, usageStatus);
	}

	public List<InvStorageShelf> findByWarehouseUuidAndIdIn(String warehouseUuid, List<Long> idList) {
		return repository.findByWarehouseUuidAndIdIn(warehouseUuid, idList);
	}




}
