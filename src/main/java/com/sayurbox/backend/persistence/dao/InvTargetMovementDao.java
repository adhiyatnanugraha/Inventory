package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvTargetMovement;
import com.sayurbox.backend.persistence.repository.InvTargetMovementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class InvTargetMovementDao {

	@Autowired
	private InvTargetMovementRepository repository;

	public InvTargetMovement get(Long id) {
		Optional<InvTargetMovement> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvTargetMovement get(String warehouse, String skuUuid, Date targetDate) {
		return repository.getByWarehouseAndSkuUuidAndTargetDate(warehouse, skuUuid, targetDate);
	}

	public List<InvTargetMovement> getByWarehouseAndTargetDate(String warehouse, Date targetDate) {
		return repository.getByWarehouseAndTargetDate(warehouse, targetDate);
	}

	public List<InvTargetMovement> findAllByWarehouseAndTargetDateAndSkuUuidIn(String warehouse, Date targetDate, List<String> skuUuids) {
		return repository.findAllByWarehouseAndTargetDateAndSkuUuidIn(warehouse, targetDate, skuUuids);
	}

	public List<InvTargetMovement> findAllByWarehouseAndTargetDate(String warehouse, Date targetDate) {
		return repository.findAllByWarehouseAndTargetDate(warehouse, targetDate);
	}

	public List<InvTargetMovement> findAll() {
		return repository.findAll();
	}

	public void saveAll(List<InvTargetMovement> targetMovements) {
		repository.saveAll(targetMovements);
	}

	public void save(InvTargetMovement targetMovement) {
		repository.save(targetMovement);
	}
}
