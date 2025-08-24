package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvWarehouseAreaRepository extends JpaRepository<InvWarehouseArea, Long>, JpaSpecificationExecutor<InvWarehouseArea> {
    List<InvWarehouseArea> findAreaByActiveTrueAndWarehouseUuid(String warehouseUuid);
    List<InvWarehouseArea> findByActiveTrueAndWarehouseUuidAndTypeId(String warehouseUuid, Integer typeId);
    InvWarehouseArea findByActiveTrueAndWarehouseUuidAndAreaName(String warehouseUuid,String areaName);
    List<InvWarehouseArea> findByActiveTrueAndWarehouseUuid(String warehouseUuid);
    List<InvWarehouseArea> findByActiveTrue();
}
