package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvSyncHistoryDetailDto extends BaseDomainDto  {
	private String skuDescription;
	private String skuNumber;
	private String supplier;
	private Date inboundDate;
	private Date expiryDate;
	private String storageUnit;
	private String beginningStock;
	private String activeStock;
	private String reason;
	private Boolean status;
	private String createdBy;
}
