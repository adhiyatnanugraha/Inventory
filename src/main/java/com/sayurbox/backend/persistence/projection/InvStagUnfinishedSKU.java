package com.sayurbox.backend.persistence.projection;

import java.time.LocalDate;

public interface InvStagUnfinishedSKU {
	Integer getTotalSKU();

	LocalDate getCreatedAt();

}
