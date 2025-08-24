package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvBrandType;
import com.sayurbox.backend.persistence.domain.InvStorageContainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvStorageContainerRepositoryCustom {

    void refresh(InvStorageContainer storageContainer);

}
