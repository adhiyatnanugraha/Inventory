package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvWarehouseGate;
import com.sayurbox.backend.persistence.repository.InvWarehouseGateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvWarehouseGateDao {

	@Autowired
	private InvWarehouseGateRepository repository;

	public InvWarehouseGate get(Long id) {
		Optional<InvWarehouseGate> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvWarehouseGate save(InvWarehouseGate obj) {
		return repository.save(obj);
	}

	public List<InvWarehouseGate> findAll() {
		return repository.findAll();
	}
}
