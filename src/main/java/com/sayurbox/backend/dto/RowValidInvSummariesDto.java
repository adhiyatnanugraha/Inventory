package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class RowValidInvSummariesDto implements Serializable {
	private Integer id;
	private String wmsPoSkuCode;
	private Long inboundDate;
	private Long expiryDate;
	private String supplierUuid;
	private String supplierName;
	private String uom;
	private String photos;
	private Boolean isExist;
	private Boolean isValid;
	private String errorMessage;

	public RowValidInvSummariesDto(String wmsPoSkuCode){
		this.wmsPoSkuCode = wmsPoSkuCode;
		this.isExist = false;
	}

}
