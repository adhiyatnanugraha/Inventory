package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvWarehouseAreaType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InvWarehouseAreaTypeRepository extends JpaRepository<InvWarehouseAreaType, Long>, JpaSpecificationExecutor<InvWarehouseAreaType> {
}
