package com.sayurbox.backend.persistence.dao;

import com.sayurbox.backend.BaseIntegrationTest;
import com.sayurbox.backend.persistence.domain.InvCodeDescription;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.Assert.*;

public class InvCodeDescriptionDaoTest extends BaseIntegrationTest {
	@Autowired
	private InvCodeDescriptionDao invCodeDescriptionDao;

	private InvCodeDescription invCodeDescription;

	@Test
	public void testInsertGetUpdate() {
		// Save
		invCodeDescription = new InvCodeDescription();
		invCodeDescription.setTypeKey("A");
		invCodeDescription.setCode("B");
		invCodeDescription.setDescription("C");
		invCodeDescriptionDao.save(invCodeDescription);
		LOGGER.info("invCodeDescription : {}", invCodeDescription);
		assertNotNull(invCodeDescription.getId());

	}
}
