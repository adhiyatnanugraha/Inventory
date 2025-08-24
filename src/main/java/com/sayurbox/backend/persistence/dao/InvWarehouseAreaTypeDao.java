package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvWarehouseAreaType;
import com.sayurbox.backend.persistence.repository.InvWarehouseAreaTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvWarehouseAreaTypeDao {

	@Autowired
	private InvWarehouseAreaTypeRepository repository;

	public InvWarehouseAreaType get(Long id) {
		Optional<InvWarehouseAreaType> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvWarehouseAreaType save(InvWarehouseAreaType obj) {
		return repository.save(obj);
	}

	public List<InvWarehouseAreaType> findAll() {
		return repository.findAll();
	}
}