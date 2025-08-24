package com.sayurbox.backend.service;

import com.sayurbox.backend.BaseIntegrationTest;
import com.sayurbox.backend.dto.InvInventorySummariesDto;
import com.sayurbox.backend.util.Utilities;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.Assert.assertNotNull;

public class InventoryServiceTest extends BaseIntegrationTest {

	@Autowired
	protected InventoryService inventoryService;
	
	@Test
	public void testSaveInventorySummaries() {
		InvInventorySummariesDto summariesDto = new InvInventorySummariesDto();
		summariesDto.setArea(anInvWarehouseArea.getId());
		summariesDto.setCodeGrade("conventional"); // conventional, imperfect, waste, semi_waste
		summariesDto.setExpiryDate(Utilities.makeDate(2021, 1, 1));
		summariesDto.setInboundDate(Utilities.getCurrentDateTime());
		summariesDto.setQty(20D);
		//summariesDto.setRipenessLevel(1);
		summariesDto.setSkuUuid("15e4f408-c4a0-11e9-bc06-42010ace910c");
		summariesDto.setSupplierName("AGRONUSANTRA");
		summariesDto.setSupplierUuid("894a82b7-c4b1-11e9-bc06-42010ace910c");
		summariesDto.setUom("pack");
		summariesDto.setPhotos("http://www.amazon.com/photo/hhdddqiq");
		summariesDto.setWarehouse("c78a5512-8e78-11e9-9220-42010ace9102"); // JK01 (Sentul)
		summariesDto.setWmsPoSkuCode("123455");
		summariesDto.setIsUnpack(false);
		summariesDto.setNote("A note");
		inventoryService.saveInventorySummaries(summariesDto);
		LOGGER.info("InvInventorySummariesDto id  : {}", summariesDto.getId());
		assertNotNull(summariesDto.getId());
	}

	@Test
	public void testSaveAndGetInventorySummaries() {
		// save
		InvInventorySummariesDto summariesDto = new InvInventorySummariesDto();
		summariesDto.setArea(anInvWarehouseArea.getId());
		summariesDto.setCodeGrade("imperfect");
		summariesDto.setExpiryDate(Utilities.makeDate(2020, 10, 10));
		summariesDto.setInboundDate(Utilities.makeDate(2020, 10, 6));
		summariesDto.setQty(1050D);
		//summariesDto.setRipenessLevel(-1);
		summariesDto.setSkuUuid("15e4f408-c4a0-11e9-bc06-42010ace910c");
		summariesDto.setSupplierName("AGRONUSANTRA");
		summariesDto.setSupplierUuid("894a82b7-c4b1-11e9-bc06-42010ace910c");
		summariesDto.setUom("gram");
		summariesDto.setPhotos("https://s3.amazon.com/photo/niof45s4f4c6");
		summariesDto.setWarehouse("c78a5512-8e78-11e9-9220-42010ace9103"); // JK01 (Sentul)
		summariesDto.setWmsPoSkuCode("4");
		summariesDto.setIsUnpack(false);
		summariesDto.setNote("A note");
		inventoryService.saveInventorySummaries(summariesDto);
		LOGGER.info("InvInventorySummariesDto id  : {}", summariesDto.getId());
		assertNotNull(summariesDto.getId());

		// get
		LOGGER.info("WmsPoSkuCode : {}", summariesDto.getWmsPoSkuCode());
		LOGGER.info("Warehouse : {}", summariesDto.getWarehouse());
		LOGGER.info("area : {}", anInvWarehouseArea);
		LOGGER.info("SkuUuid : {}", summariesDto.getSkuUuid());
		LOGGER.info("CodeGrade : {}", summariesDto.getCodeGrade());
		LOGGER.info("ExpiryDate : {}", summariesDto.getExpiryDate());
		InvInventorySummariesDto summariesDto2 = inventoryService.getSummaries(summariesDto.getWmsPoSkuCode(), summariesDto.getWarehouse(),
				anInvWarehouseArea, summariesDto.getSkuUuid(), summariesDto.getCodeGrade(), summariesDto.getExpiryDate());
		LOGGER.info("summariesDto2  : {}", summariesDto2);
		assertNotNull(summariesDto2);
	}

}
