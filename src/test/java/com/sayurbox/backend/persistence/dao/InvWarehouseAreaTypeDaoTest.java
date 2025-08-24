package com.sayurbox.backend.persistence.dao;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.sayurbox.backend.BaseIntegrationTest;
import com.sayurbox.backend.persistence.domain.InvWarehouseAreaType;

public class InvWarehouseAreaTypeDaoTest extends BaseIntegrationTest {

	@Autowired
	private InvWarehouseAreaTypeDao invWarehouseAreaTypeDao;

	private InvWarehouseAreaType warehouseAreaType;

	@Before
	public void before() {
		warehouseAreaType = new InvWarehouseAreaType();
		warehouseAreaType.setTypeName("Good");
		warehouseAreaType=invWarehouseAreaTypeDao.save(warehouseAreaType);
		LOGGER.info("InvWarehouseAreaType : {}", warehouseAreaType);
		assertNotNull(warehouseAreaType.getId());
	}

	@Test
	public void TestGetDataByID() {
		InvWarehouseAreaType objToTest = invWarehouseAreaTypeDao.get(warehouseAreaType.getId());
		LOGGER.info("TestGetDataByID  : {}", objToTest);
		assertSame(warehouseAreaType.getId(), objToTest.getId());
	}

	@Test
	public void TestSaveData() {
		InvWarehouseAreaType objToTest = new InvWarehouseAreaType();
		objToTest.setTypeName("GoodGood");
		objToTest = invWarehouseAreaTypeDao.save(objToTest);
		LOGGER.info("TestSaveData : {}", objToTest);
		assertNotNull(objToTest);
	}

	@Test
	public void TestUpdateData() {

		InvWarehouseAreaType objToTest = new InvWarehouseAreaType();
		objToTest = warehouseAreaType;
		objToTest.setTypeName("GoodUpdate");
		objToTest = invWarehouseAreaTypeDao.save(objToTest);
		LOGGER.info("TestUpdateData : {}", objToTest);
		assertSame("GoodUpdate", objToTest.getTypeName());
	}

}
