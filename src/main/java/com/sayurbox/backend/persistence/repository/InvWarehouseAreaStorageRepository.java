package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.domain.InvWarehouseAreaStorage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvWarehouseAreaStorageRepository extends JpaRepository<InvWarehouseAreaStorage, Long>, JpaSpecificationExecutor<InvWarehouseAreaStorage> {
    List<InvWarehouseAreaStorage> findAllByActiveTrueAndArea(InvWarehouseArea area);
    List<InvWarehouseAreaStorage> findAllByActiveTrue();
}
