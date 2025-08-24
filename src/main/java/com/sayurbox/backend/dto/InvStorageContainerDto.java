package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(callSuper=false)
public class InvStorageContainerDto extends BaseDomainDto {

	private String warehouseUuid;
	private String warehouseName;
	private String warehouseCode;
	private String code;
	private String containerCode;
	private String usageStatus;
	private String storageCondition;
	private String storageType;
	private Boolean lidContainer;
}
