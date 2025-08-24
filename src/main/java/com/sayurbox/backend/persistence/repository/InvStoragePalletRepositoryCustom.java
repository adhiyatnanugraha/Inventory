package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStoragePallet;
import org.springframework.stereotype.Repository;

@Repository
public interface InvStoragePalletRepositoryCustom {

    void refresh(InvStoragePallet storage);

}
