package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvStorageShelf;
import org.springframework.stereotype.Repository;

@Repository
public interface InvStorageShelfRepositoryCustom {

    void refresh(InvStorageShelf storage);

}
