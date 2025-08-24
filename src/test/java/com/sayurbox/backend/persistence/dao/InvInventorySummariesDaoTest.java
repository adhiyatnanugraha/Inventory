package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.BaseIntegrationTest;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class InvInventorySummariesDaoTest extends BaseIntegrationTest {
	//@Before
	//public void before() {

	//}

	@Test
	public void testGetById() {
		InvInventorySummaries obj = invInventorySummariesDao.get(anInvInventorySummaries.getId());
		LOGGER.info("InvInventorySummaries  : {}", obj);
		assertNotNull(obj);
	}

	@Test
	public void testUpdate() {
		anInvInventorySummaries.setQty(30D);
		anInvInventorySummaries.setCodeGrade("imperfect");
		invInventorySummariesDao.save(anInvInventorySummaries);

		InvInventorySummaries obj = invInventorySummariesDao.get(anInvInventorySummaries.getId());
		LOGGER.info("InvInventorySummaries  : {}", obj);
		assertNotNull(obj);
		assertEquals(30D, obj.getQty(), 0.001);
		assertEquals("imperfect", obj.getCodeGrade());
	}

	@Test
	public void testDelete() {
		invInventorySummariesDao.delete(anInvInventorySummaries);

		InvInventorySummaries obj = invInventorySummariesDao.get(anInvInventorySummaries.getId());
		LOGGER.info("InvInventorySummaries  : {}", obj);
		assertNull(obj);
	}

	@Test
	public void testGetByKey() {
		InvInventorySummaries obj = invInventorySummariesDao.get(anInvInventorySummaries.getWmsPoSkuCode(),
				anInvInventorySummaries.getWarehouse(), anInvInventorySummaries.getArea(), anInvInventorySummaries.getSkuUuid(),
				anInvInventorySummaries.getCodeGrade(), anInvInventorySummaries.getExpiryDate());
		LOGGER.info("InvInventorySummaries  : {}", obj);
		assertNotNull(obj);
	}
}
