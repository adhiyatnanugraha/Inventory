package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OssBaseDto implements Serializable {

	private String id;

	private String createdBy;
	
	private Long createdAt;

	private String updatedBy;
	
	private Long updatedAt;

	private Boolean isActive;
}
