package com.sayurbox.backend.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public abstract class BaseDomainDto implements Serializable {
	private Long id;
	private Date createdAt;
}
