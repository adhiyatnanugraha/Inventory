package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvTargetRepack;
import com.sayurbox.backend.persistence.repository.InvTargetRepackRepository;
import com.sayurbox.backend.util.Utilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class InvTargetRepackDao {
	private static final String SLOT_COLUMN = "slot";

	@Autowired
	private InvTargetRepackRepository repository;

	public InvTargetRepack get(Long id) {
		Optional<InvTargetRepack> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvTargetRepack get(String warehouse, String skuUuid, Date targetDate, String slot) {
		return repository.getByWarehouseAndSkuUuidAndTargetDateAndSlot(warehouse, skuUuid, targetDate, slot);
	}

	public InvTargetRepack getLastSlot(String warehouse, String skuUuid, Date targetDate) {
		List<InvTargetRepack> targetRepacks = repository.findAllByWarehouseAndSkuUuidAndTargetDate(warehouse, skuUuid, targetDate, Sort.by(Sort.Order.desc(SLOT_COLUMN)));

		return Utilities.isNotBlank(targetRepacks) ? targetRepacks.get(0) : null;
	}

	public List<InvTargetRepack> findAllByWarehouseAndTargetDateAndSkuUuidIn(String warehouse, Date targetDate, List<String> skuUuids) {
		return repository.findAllByWarehouseAndTargetDateAndSkuUuidIn(warehouse, targetDate, skuUuids);
	}

	public List<InvTargetRepack> findAllByWarehouseAndTargetDate(String warehouse, Date targetDate) {
		return repository.findAllByWarehouseAndTargetDate(warehouse, targetDate);
	}

	public List<InvTargetRepack> findAllByWarehouseAndSkuUuidAndTargetDate(String warehouse, String skuUuid, Date targetDate) {
		return repository.findAllByWarehouseAndSkuUuidAndTargetDate(warehouse, skuUuid, targetDate, Sort.by(SLOT_COLUMN));
	}

	public List<InvTargetRepack> findAll() {
		return repository.findAll();
	}

	public void saveAll(List<InvTargetRepack>  targetRepacks) {
		repository.saveAll(targetRepacks);
	}

	public void save(InvTargetRepack targetRepack) {
		repository.save(targetRepack);
	}
}
