package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvTargetRepack;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface InvTargetRepackRepository extends JpaRepository<InvTargetRepack, Long>, JpaSpecificationExecutor<InvTargetRepack> {
	List<InvTargetRepack> findAllByWarehouseAndTargetDateAndSkuUuidIn(String warehouse, Date targetDate, List<String> skuUuids);
	List<InvTargetRepack> findAllByWarehouseAndTargetDate(String warehouse, Date targetDate);
	List<InvTargetRepack> findAllByWarehouseAndSkuUuidAndTargetDate(String warehouse, String skuUuid, Date targetDate, Sort sort);
	InvTargetRepack getByWarehouseAndSkuUuidAndTargetDateAndSlot(String warehouse, String skuUuid, Date targetDate, String slot);
}
