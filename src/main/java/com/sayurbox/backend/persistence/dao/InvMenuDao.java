package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvMenu;
import com.sayurbox.backend.persistence.repository.InvMenuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvMenuDao {

    @Autowired
    private InvMenuRepository repository;

    public InvMenu get(Long id) {
        Optional<InvMenu> opt = repository.findById(id);
        return opt.orElse(null);
    }

    public List<InvMenu> findByCodeIn(List<String> codes){
        return repository.findByMenuCodeIn(codes);
    }

    public List<InvMenu> findAll() {
        return repository.findAllByIsActive(1);
    }
}
