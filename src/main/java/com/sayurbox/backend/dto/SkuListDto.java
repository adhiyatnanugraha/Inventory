package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkuListDto implements Serializable {
	private static final long serialVersionUID = 3182587295771987591L;

	private String skuUuid;

	private String skuNumber;

	private String skuDescription;
	
	private String storageType;
}
