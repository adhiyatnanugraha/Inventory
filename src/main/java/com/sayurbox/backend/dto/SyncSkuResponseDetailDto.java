package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SyncSkuResponseDetailDto implements Serializable {

	@JsonProperty("skuNumber")
	private String skuNumber;
	@JsonProperty("SupplierName")
	private String supplierName;
	@JsonProperty("sku_uuid")
	private String skuUuid;
	@JsonProperty("skuDescription")
	private String skuDescription;
	
}
