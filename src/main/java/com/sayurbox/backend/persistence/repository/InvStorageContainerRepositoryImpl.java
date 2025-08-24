package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStorageContainer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;

public class InvStorageContainerRepositoryImpl implements InvStorageContainerRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void refresh(InvStorageContainer storageContainer) {
       em.refresh(storageContainer);
    }
}
