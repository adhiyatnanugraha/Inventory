package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class JobSheetDto extends BaseDomainDto {
	private Integer jobStatus;
	private String warehouseSource;
	private String warehouseDestination;
	private Long areaSource;
	private Long areaDestination;
	private String areaName;
	private List<PoSkuDto> list;
}
