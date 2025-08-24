package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.WarehousesDto;
import com.sayurbox.backend.persistence.dao.InvWarehouseAreaDao;
import com.sayurbox.backend.persistence.dao.InvWarehouseAreaStorageDao;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.domain.InvWarehouseAreaStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WarehouseService extends BaseService {
	@Autowired
	private InvWarehouseAreaDao warehouseAreaDao;

	@Autowired
	private InvWarehouseAreaStorageDao warehouseAreaStorageDao;

	@Autowired
	private OssService ossService;

	public InvWarehouseArea getWarehouseArea(Long id) {
		return warehouseAreaDao.get(id);
	}

	public List<InvWarehouseAreaStorage> getAllStorageByArea(InvWarehouseArea area) {
		return warehouseAreaStorageDao.findAllByArea(area);
	}

	public WarehousesDto getWarehouseFromOss(String warehouseUuid) {
		WarehousesDto warehousesDto = null;
		try {
			warehousesDto = ossService.getWarehouse(warehouseUuid);
		} catch (Exception e) {
			logger.error("Error:", e);
		}
		return warehousesDto;
	}
}
