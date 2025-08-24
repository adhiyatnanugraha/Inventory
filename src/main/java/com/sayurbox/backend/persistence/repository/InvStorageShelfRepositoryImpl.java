package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStoragePallet;
import com.sayurbox.backend.persistence.domain.InvStorageShelf;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

public class InvStorageShelfRepositoryImpl implements InvStorageShelfRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void refresh(InvStorageShelf storage) {
       em.refresh(storage);
    }
}
