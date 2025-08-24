package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStoragePallet;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

public class InvStoragePalletRepositoryImpl implements InvStoragePalletRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void refresh(InvStoragePallet storage) {
       em.refresh(storage);
    }
}
