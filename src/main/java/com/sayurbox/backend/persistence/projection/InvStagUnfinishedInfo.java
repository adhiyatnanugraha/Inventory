package com.sayurbox.backend.persistence.projection;

import java.time.LocalDate;

public interface InvStagUnfinishedInfo {
	LocalDate getCreatedAt();

	Integer getAreaSource();

}
