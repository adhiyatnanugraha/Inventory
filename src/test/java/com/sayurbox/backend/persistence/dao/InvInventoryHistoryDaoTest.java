package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.BaseIntegrationTest;
import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.util.Utilities;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

import static org.junit.Assert.*;

public class InvInventoryHistoryDaoTest extends BaseIntegrationTest {

	@Autowired
	private InvInventoryHistoryDao invInventoryHistoryDao;

	@Autowired
	private InvStagingJobDao invStagingJobDao;

	@Autowired
	private InvStagingDao invStagingDao;

	private InvInventoryHistory anInvInventoryHistory;
	private InvStagingJob anInvStagingJob;
	private InvStaging anInvStaging;

	@Before
	public void before() {
		anInvStagingJob = new InvStagingJob();
		anInvStagingJob.setCreatedAt(new Date());
		anInvStagingJob.setCreatedBy("SYSTEM");
		anInvStagingJob.setCodeTransaction("stock_take"); // stock_take, stock_transfer, movement
		anInvStagingJob.setStatus(0);
		anInvStagingJob.setWarehouseSource("c78a5512-8e78-11e9-9220-42010ace9102"); // JK01 (Sentul)
		anInvStagingJob.setAreaSource(anInvWarehouseArea);
		invStagingJobDao.save(anInvStagingJob);
		assertNotNull(anInvStagingJob.getId());

		anInvStaging = new InvStaging();
		anInvStaging.setInvStagingJob(anInvStagingJob);
		anInvStaging.setCodeGrade("conventional"); // conventional, imperfect, waste, semi_waste
		anInvStaging.setExpiryDate(Utilities.makeDate(2021, 12, 31));
		anInvStaging.setInboundDate(Utilities.getCurrentDateTime());
		anInvStaging.setQty(20D);
		anInvStaging.setRipenessLevel(1);
		anInvStaging.setSkuUuid("c78r4512-8gt8-1ne9-9n60-42010ace94g7");
		anInvStaging.setUom("pack");
		anInvStaging.setWmsPoSkuCode("123456");
		invStagingDao.save(anInvStaging);
		assertNotNull(anInvStaging.getId());

		anInvInventoryHistory = new InvInventoryHistory();
		anInvInventoryHistory.setCodeGrade(anInvStaging.getCodeGrade()); // conventional, imperfect, waste, semi_waste
		anInvInventoryHistory.setCodeTransaction(anInvStagingJob.getCodeTransaction()); // stock_take, stock_transfer, movement
		anInvInventoryHistory.setExpiryDate(anInvStaging.getExpiryDate());
		anInvInventoryHistory.setInboundDate(anInvStaging.getInboundDate());
		anInvInventoryHistory.setQty(anInvStaging.getQty());
		anInvInventoryHistory.setRipenessLevel(anInvStaging.getRipenessLevel());
		anInvInventoryHistory.setSkuUuid("13679c8f-c4a0-11e9-bc06-42010ace910c");
		anInvInventoryHistory.setSupplierName("AGRONUSANTRA");
		anInvInventoryHistory.setSupplierUuid("894a82b7-c4b1-11e9-bc06-42010ace910c");
		anInvInventoryHistory.setUom(anInvStaging.getUom());
		anInvInventoryHistory.setPack(anInvStaging.getPack());
		anInvInventoryHistory.setWarehouseSource(anInvStagingJob.getWarehouseSource());
		anInvInventoryHistory.setWmsPoSkuCode(anInvStaging.getWmsPoSkuCode());
		anInvInventoryHistory.setParentId(anInvStaging.getParentId());
		anInvInventoryHistory.setIsUnpack(anInvStaging.getIsUnpack());
		anInvInventoryHistory.setInvStaging(anInvStaging);
		anInvInventoryHistory.setNote("A note");
		invInventoryHistoryDao.save(anInvInventoryHistory);
		assertNotNull(anInvInventoryHistory.getId());	// create test
	}

	@Test
	public void testGetById() {
		InvInventoryHistory obj = invInventoryHistoryDao.get(anInvInventoryHistory.getId());
		LOGGER.info("InvInventoryHistory  : {}", obj);
		assertNotNull(obj);
	}

	@Test
	public void testUpdate() {
		anInvInventoryHistory.setQty(40D);
		anInvInventoryHistory.setCodeGrade("imperfect");
		invInventoryHistoryDao.save(anInvInventoryHistory);

		InvInventoryHistory obj = invInventoryHistoryDao.get(anInvInventoryHistory.getId());
		LOGGER.info("InvInventoryHistory  : {}", obj);
		assertNotNull(obj);
		assertEquals(40D, obj.getQty(), 0.001);
		assertEquals("imperfect", obj.getCodeGrade());
	}

	@Test
	public void testDelete() {
		invInventoryHistoryDao.delete(anInvInventoryHistory);

		InvInventoryHistory obj = invInventoryHistoryDao.get(anInvInventoryHistory.getId());
		LOGGER.info("InvInventoryHistory  : {}", obj);
		assertNull(obj);
	}
}
