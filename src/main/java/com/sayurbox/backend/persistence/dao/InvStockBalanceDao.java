package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvStockBalance;
import com.sayurbox.backend.persistence.repository.InvStockBalanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvStockBalanceDao {

	@Autowired
	private InvStockBalanceRepository repository;

	public InvStockBalance get(Long id) {
		Optional<InvStockBalance> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public List<InvStockBalance> findAll() {
		return repository.findAll();
	}

	public void saveAll(List<InvStockBalance> stockBalances) {
		repository.saveAll(stockBalances);
	}

	public void save(InvStockBalance stockBalance) {
		repository.save(stockBalance);
	}
}
