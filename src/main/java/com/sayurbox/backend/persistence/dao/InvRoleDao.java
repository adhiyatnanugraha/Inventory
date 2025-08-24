package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvRole;
import com.sayurbox.backend.persistence.repository.InvRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvRoleDao {

    @Autowired
    private InvRoleRepository repository;

    public InvRole get(Long id) {
        Optional<InvRole> opt = repository.findById(id);
        return opt.orElse(null);
    }

    public List<InvRole> findAll() {
        return repository.findAll();
    }
}
