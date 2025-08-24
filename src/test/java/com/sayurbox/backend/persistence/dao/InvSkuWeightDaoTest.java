package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.BaseIntegrationTest;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.persistence.projection.InvStagUnfinishedInfo;
import com.sayurbox.backend.persistence.projection.InvStagUnfinishedSKU;
import com.sayurbox.backend.persistence.projection.InvStagUnfinishedView;
import com.sayurbox.backend.util.Utilities;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class InvSkuWeightDaoTest extends BaseIntegrationTest {

	@Autowired
	private InvStagingJobDao invStagingJobDao;

	@Autowired
	private InvStagingDao invStagingDao;

	private InvStaging anInvStaging;
	private InvStagingJob anInvStagingJob;
	private String emailToTest = "devonebyone@sayurbox.com";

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
		assertNotNull(anInvStaging.getId()); // create test
	}

	private void listForUnfinished() {
		InvStaging testData = new InvStaging();
		testData.setInvStagingJob(anInvStagingJob);
		testData.setCodeGrade("conventional"); // conventional, imperfect, waste, semi_waste
		testData.setExpiryDate(Utilities.makeDate(2021, 12, 31));
		testData.setInboundDate(Utilities.getCurrentDateTime());
		testData.setQty(20D);
		testData.setRipenessLevel(1);
		testData.setSkuUuid("c78r4512-8gt8-1ne9-9n60-42010ace94g7");
		testData.setUom("pack");
		testData.setWmsPoSkuCode("123456");
		testData.setCreatedBy(emailToTest);
		invStagingDao.save(testData);

		testData = new InvStaging();
		testData.setInvStagingJob(anInvStagingJob);
		testData.setCodeGrade("conventional"); // conventional, imperfect, waste, semi_waste
		testData.setExpiryDate(Utilities.makeDate(2021, 12, 31));
		testData.setInboundDate(Utilities.getCurrentDateTime());
		testData.setQty(10D);
		testData.setRipenessLevel(2);
		testData.setSkuUuid("c78r4512-8gt8-1ne9-9n60-42010ace94g7");
		testData.setUom("pack");
		testData.setWmsPoSkuCode("123456");
		testData.setCreatedBy(emailToTest);
		invStagingDao.save(testData);
	}

	@Test
	public void testGetById() {
		InvStaging obj = invStagingDao.get(anInvStaging.getId());
		LOGGER.info("InvStaging  : {}", obj);
		assertNotNull(obj);
	}

	@Test
	public void testGetJobById() {
		InvStagingJob obj = invStagingJobDao.get(anInvStagingJob.getId());
		LOGGER.info("InvStagingJob  : {}", obj);
		assertNotNull(obj);
	}

	@Test
	public void testUpdate() {
		anInvStaging.setQty(30D);
		anInvStaging.setCodeGrade("imperfect");
		invStagingDao.save(anInvStaging);

		InvStaging obj = invStagingDao.get(anInvStaging.getId());
		LOGGER.info("InvStaging  : {}", obj);
		assertNotNull(obj);
		assertEquals(30D, obj.getQty(), 0.001);
		assertEquals("imperfect", obj.getCodeGrade());
	}
	
	@Test
	public void testListSave() {
		List<InvStaging> listToTest = new ArrayList<>();
		InvStaging testData = new InvStaging();
		testData.setCodeGrade("conventional"); // conventional, imperfect, waste, semi_waste
		testData.setExpiryDate(Utilities.makeDate(2021, 12, 31));
		testData.setInboundDate(Utilities.getCurrentDateTime());
		testData.setQty(20D);
		testData.setRipenessLevel(1);
		testData.setSkuUuid("c78r4512-8gt8-1ne9-9n60-42010ace94g7");
		testData.setUom("pack");
		testData.setWmsPoSkuCode("123456");
		testData.setCreatedBy(emailToTest);
		listToTest.add(testData);

		testData = new InvStaging();
		testData.setCodeGrade("conventional"); // conventional, imperfect, waste, semi_waste
		testData.setExpiryDate(Utilities.makeDate(2021, 12, 31));
		testData.setInboundDate(Utilities.getCurrentDateTime());
		testData.setQty(10D);
		testData.setRipenessLevel(2);
		testData.setSkuUuid("c78r4512-8gt8-1ne9-9n60-42010ace94g8");
		testData.setUom("pack");
		testData.setWmsPoSkuCode("123456");
		testData.setCreatedBy(emailToTest);
		listToTest.add(testData);
		List<InvStaging> rslTest = invStagingDao.saveList(listToTest);
		
		LOGGER.info("testListSave  : {}", rslTest
				.size());
		assertNotNull(rslTest);
	}

	@Test
	public void testDelete() {
		invStagingDao.delete(anInvStaging);

		InvStaging obj = invStagingDao.get(anInvStaging.getId());
		LOGGER.info("InvStaging  : {}", obj);
		assertNull(obj);
	}

	//@Test
	//public void testUnfinishedStocktakeSKU() {
	//	listForUnfinished();
	//	List<InvStagUnfinishedSKU> listToTest = invStagingDao.getUnfinishedStocktakeSKU(emailToTest);
	//	LOGGER.info("testUnfinishedStocktakeSKU  : {}", listToTest.size());
	//	assertNotNull(listToTest);
	//}
	//@Test
	//public void testUnfinishedEntryStocktakeInfo() {
	//	listForUnfinished();
	//	List<InvStagUnfinishedInfo> listToTest = invStagingDao.getUnfinishedStocktakeInfo(emailToTest);
	//	LOGGER.info("testUnfinishedEntryStocktakeInfo  : {}", listToTest.size());
	//	assertNotNull(listToTest);
	//}
	
	//@Test
	//public void testUnfinishedEntryStocktakeView() {
	//	listForUnfinished();
	//	List<InvStagUnfinishedView> listToTest = invStagingDao.getUnfinishedStocktakeView(emailToTest);
	//	LOGGER.info("testUnfinishedEntryStocktakeView  : {}", listToTest.size());
	//	assertNotNull(listToTest);
	//}
}
