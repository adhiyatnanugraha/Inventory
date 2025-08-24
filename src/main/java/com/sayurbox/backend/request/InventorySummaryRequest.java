package com.sayurbox.backend.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.sayurbox.backend.request.LocationStorageRequest;

import java.util.List;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InventorySummaryRequest {
	private String codeTransaction;
	private String poSkuCode;
	private String warehouseSource;
	private String warehouseDestination;
	private Long areaSource;
	private Long areaDestination;
	private String skuUuid;
	private String supplierUuid;
	private String supplierName;
	private Integer ripenessLevel;
	private Long expiryDate;
	private Long inboundDate;
	private String photo;
	private Double qty;
	private String uom;
}
