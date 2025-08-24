package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvMenuAccess;
import com.sayurbox.backend.persistence.repository.InvMenuAccessRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvMenuAccessDao {

    @Autowired
    private InvMenuAccessRepository repository;

    public InvMenuAccess get(Long id) {
        Optional<InvMenuAccess> opt = repository.findById(id);
        return opt.orElse(null);
    }

    public List<InvMenuAccess> findAll() {
        return repository.findAll();
    }

    public List<InvMenuAccess> findByUser(Long userId){
        return repository.findByUserId(userId);
    }

    public List<InvMenuAccess> save(List<InvMenuAccess> obj){
        return repository.saveAll(obj);
    }

    public void deleteAll(List<InvMenuAccess> obj){
        repository.deleteAll(obj);
    }
}
