package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvTargetMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface InvTargetMovementRepository extends JpaRepository<InvTargetMovement, Long>, JpaSpecificationExecutor<InvTargetMovement> {
	List<InvTargetMovement> findAllByWarehouseAndTargetDateAndSkuUuidIn(String warehouse, Date targetDate, List<String> skuUuids);
	List<InvTargetMovement> findAllByWarehouseAndTargetDate(String warehouse, Date targetDate);
	InvTargetMovement getByWarehouseAndSkuUuidAndTargetDate(String warehouse, String skuUuid, Date targetDate);
	List<InvTargetMovement> getByWarehouseAndTargetDate(String warehouse, Date targetDate);
}
