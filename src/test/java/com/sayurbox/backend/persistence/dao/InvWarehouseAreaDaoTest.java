package com.sayurbox.backend.persistence.dao;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.sayurbox.backend.BaseIntegrationTest;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.domain.InvWarehouseAreaType;

public class InvWarehouseAreaDaoTest extends BaseIntegrationTest {
	@Autowired
	private InvWarehouseAreaTypeDao invWarehouseAreaTypeDao;

	@Autowired
	private InvWarehouseAreaDao invWarehouseAreaDao;

	private InvWarehouseAreaType warehouseAreaType;

	private InvWarehouseArea warehouseArea;

	@Before
	public void before() {
		warehouseAreaType = new InvWarehouseAreaType();
		warehouseAreaType.setTypeName("Storage Area");
		warehouseAreaType = invWarehouseAreaTypeDao.save(warehouseAreaType);

		int typeId = warehouseAreaType.getId().intValue();
		warehouseArea = new InvWarehouseArea();
		warehouseArea.setWarehouseUuid("test01-dhwihdw-hidhwod");
		warehouseArea.setWarehouseCode("JK01");
		warehouseArea.setAreaName("Jakarta");
		warehouseArea.setTypeId(typeId);
		warehouseArea = invWarehouseAreaDao.save(warehouseArea);
	}

	@Test
	public void TestGetDataByID() {
		InvWarehouseArea objToTest = invWarehouseAreaDao.get(warehouseArea.getId());
		LOGGER.info("TestGetDataByID  : {}", objToTest);
		assertSame(warehouseArea.getId(), objToTest.getId());
	}

	@Test
	public void TestSaveData() {
		int typeId = warehouseAreaType.getId().intValue();
		InvWarehouseArea objToTest = new InvWarehouseArea();
		objToTest.setWarehouseUuid("Test02-dhwoidw-hidhwod");
		objToTest.setWarehouseCode("Jp013");
		objToTest.setAreaName("Jaka3rt3a");
		objToTest.setTypeId(typeId);
		objToTest = invWarehouseAreaDao.save(objToTest);
		LOGGER.info("TestSaveData : {}", objToTest);
		assertNotNull(objToTest.getId());
	}

	@Test
	public void TestUpdateData() {
		InvWarehouseArea objToTest = new InvWarehouseArea();
		objToTest = warehouseArea;
		objToTest.setWarehouseUuid("Test03-dhmwioq-aieioe");
		objToTest.setWarehouseCode("WH02");
		objToTest.setAreaName("Surabaya");
		objToTest = invWarehouseAreaDao.save(objToTest);
		LOGGER.info("TestUpdateData : {}", objToTest);
		assertSame("Test03-dhmwioq-aieioe", objToTest.getWarehouseUuid());
	}
}
