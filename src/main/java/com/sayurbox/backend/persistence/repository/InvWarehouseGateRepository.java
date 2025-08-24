package com.sayurbox.backend.persistence.repository;


import com.sayurbox.backend.persistence.domain.InvWarehouseGate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface InvWarehouseGateRepository extends JpaRepository<InvWarehouseGate, Long>, JpaSpecificationExecutor<InvWarehouseGate> {
}
