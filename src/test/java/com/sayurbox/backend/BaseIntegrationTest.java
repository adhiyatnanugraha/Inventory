package com.sayurbox.backend;

import com.sayurbox.backend.persistence.dao.InvInventorySummariesDao;
import com.sayurbox.backend.persistence.dao.InvWarehouseAreaDao;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.util.Utilities;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.util.Date;

import static org.junit.Assert.assertNotNull;

@ActiveProfiles("test")
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = SayurboxBackendApplicationTest.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public abstract class BaseIntegrationTest {
    protected final Logger LOGGER = LoggerFactory.getLogger(getClass());

    @Autowired
    protected InvWarehouseAreaDao invWarehouseAreaDao;

    @Autowired
    protected InvInventorySummariesDao invInventorySummariesDao;

    protected InvInventorySummaries anInvInventorySummaries;
    protected InvWarehouseArea anInvWarehouseArea;

    @Before
    public void before() {
        // warehouse area
        anInvWarehouseArea = new InvWarehouseArea();
        anInvWarehouseArea.setCreatedBy("SYSTEM");
        anInvWarehouseArea.setCreatedAt(new Date());
        anInvWarehouseArea.setWarehouseUuid("c78a5512-8e78-11e9-9220-42010ace9102");
        anInvWarehouseArea.setWarehouseCode("JK01");
        anInvWarehouseArea.setAreaName("Storage Ambient");
        anInvWarehouseArea.setTypeId(1);
        invWarehouseAreaDao.save(anInvWarehouseArea);
        LOGGER.info("anInvWarehouseArea : {}", anInvWarehouseArea);
        assertNotNull(anInvWarehouseArea.getId());

        // inventory summaries
        anInvInventorySummaries = new InvInventorySummaries();
        anInvInventorySummaries.setArea(anInvWarehouseArea);
        anInvInventorySummaries.setCodeGrade("conventional"); // conventional, imperfect, waste, semi_waste
        anInvInventorySummaries.setExpiryDate(Utilities.makeDate(2020, 12, 31));
        anInvInventorySummaries.setInboundDate(Utilities.getCurrentDateTime());
        anInvInventorySummaries.setQty(20D);
        anInvInventorySummaries.setSkuUuid("15e4f408-c4a0-11e9-bc06-42010ace910c");
        anInvInventorySummaries.setSupplierName("AGRONUSANTRA");
        anInvInventorySummaries.setSupplierUuid("894a82b7-c4b1-11e9-bc06-42010ace910c");
        anInvInventorySummaries.setUom("pack");
        anInvInventorySummaries.setPack(2);
        anInvInventorySummaries.setPhotos("http://www.amazon.com/photo/hhdddqiq");
        anInvInventorySummaries.setWarehouse("c78a5512-8e78-11e9-9220-42010ace9102"); // JK01 (Sentul)
        anInvInventorySummaries.setWmsPoSkuCode("123455");
        anInvInventorySummaries.setIsUnpack(false);
        anInvInventorySummaries.setNote("A note");
        invInventorySummariesDao.save(anInvInventorySummaries);
        LOGGER.info("anInvInventorySummaries : {}", anInvInventorySummaries);
        assertNotNull(anInvInventorySummaries.getId()); // create test
    }
}
