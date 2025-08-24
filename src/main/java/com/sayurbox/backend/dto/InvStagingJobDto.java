package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvStagingJobDto extends BaseDomainDto  {
	private String codeTransaction;
	private Integer status;
	private Integer skuCount;
	private String warehouseSource;
	private String warehouseDestination;
	private Long areaSource;
	private String areaSourceName;
	private Long areaDestination;
	private String areaDestinationName;
	private List<PoSkuDto> list;
}
