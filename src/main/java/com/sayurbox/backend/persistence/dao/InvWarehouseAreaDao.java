package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.repository.InvWarehouseAreaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class InvWarehouseAreaDao {

	@Autowired
	private InvWarehouseAreaRepository repository;

	public InvWarehouseArea get(Long id) {
		Optional<InvWarehouseArea> opt = repository.findById(id);
		return opt.orElse(null);
	}

	public InvWarehouseArea getByWarehouseUuidAndTypeId(String warehouseUuid, Integer typeId) {
		List<InvWarehouseArea> areas = repository.findByActiveTrueAndWarehouseUuidAndTypeId(warehouseUuid, typeId);
		return areas != null ? areas.get(0) : null;
	}

	public InvWarehouseArea save(InvWarehouseArea obj) {
		return repository.save(obj);
	}

	public List<InvWarehouseArea> findAll() {
		return repository.findByActiveTrue();
	}

	public List<InvWarehouseArea> findAreaByWarehouseUuid(String warehouseUuid) {
		return repository.findByActiveTrueAndWarehouseUuid(warehouseUuid);
	}

	public List<InvWarehouseArea> findByWarehouseUuidAndTypeId(String warehouseUuid, Integer typeId) {
		return repository.findByActiveTrueAndWarehouseUuidAndTypeId(warehouseUuid, typeId);
	}

	public InvWarehouseArea findByWarehouseUuidAndAreaName(String warehouseUuid,String areaName) {
		return repository.findByActiveTrueAndWarehouseUuidAndAreaName(warehouseUuid,areaName);
	}


}
