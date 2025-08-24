package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.domain.InvWarehouseAreaStorage;
import com.sayurbox.backend.persistence.repository.InvWarehouseAreaStorageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvWarehouseAreaStorageDao {

    @Autowired
    private InvWarehouseAreaStorageRepository repository;

    public InvWarehouseAreaStorage get(Long id) {
        Optional<InvWarehouseAreaStorage> opt = repository.findById(id);
        return opt.orElse(null);
    }

    public List<InvWarehouseAreaStorage> findAllByArea(InvWarehouseArea area) {
        return repository.findAllByActiveTrueAndArea(area);
    }

    public List<InvWarehouseAreaStorage> findAll() {
        return repository.findAllByActiveTrue();
    }
}
