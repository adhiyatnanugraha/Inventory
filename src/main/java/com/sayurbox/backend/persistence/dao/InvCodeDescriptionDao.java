package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvCodeDescription;
import com.sayurbox.backend.persistence.repository.InvCodeDescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvCodeDescriptionDao {
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Order.asc("id"));

    @Autowired
    private InvCodeDescriptionRepository repository;

    public InvCodeDescription get(Long id) {
        Optional<InvCodeDescription> opt = repository.findById(id);
        return opt.orElse(null);
    }

    public List<InvCodeDescription> findAll() {
        return repository.findAll();
    }

    public InvCodeDescription save(InvCodeDescription obj) {
        return repository.save(obj);
    }

    public List<InvCodeDescription> findGradeWaste(){
        return repository.findGradeWaste();
    }

    public List<InvCodeDescription> findAllByType(String type){
        return repository.findAllByTypeKey(type, DEFAULT_SORT);
    }
}
