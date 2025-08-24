package com.sayurbox.backend.persistence.projection;

import java.time.LocalDate;

public interface InvStagUnfinishedView {
	Integer getId();

	String getSkuNUmber();

	String getUom();

	String getCodeGrade();

	Integer getRipenessLevel();

	LocalDate getExpiryDate();

	LocalDate getInBoundDate();

}
