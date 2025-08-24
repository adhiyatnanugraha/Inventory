package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvSyncHistoryDto extends BaseDomainDto  {
	private String module;
	private Boolean result;
	private String warehouseUuid;
	private String supplierUuid;
	private String responseMessage;
	private String createdBy;
	private String updatedBy;
	private Date updatedAt;
	private List<InvSyncHistoryDetailDto> syncDetailDto;
}
