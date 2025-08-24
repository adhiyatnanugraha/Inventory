package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TargetRepackDto implements Serializable {
	private String warehouse;
	private String skuUuid;
	private String skuName;
	private Date targetDate;
	private Integer targetUom;
	private Integer targetUos;
	private String slot;
	private Integer totalPack = 0;
	private Double totalPackUos = 0D;

	public TargetRepackDto(String warehouse, String skuUuid, String skuName, Date targetDate,
						   Integer totalPack, Double totalPackUos, Integer targetUom, Integer targetUos, String slot) {
		this.warehouse = warehouse;
		this.skuUuid = skuUuid;
		this.skuName = skuName;
		this.targetDate = targetDate;
		this.totalPack = totalPack;
		this.totalPackUos = totalPackUos;
		this.targetUom = targetUom;
		this.targetUos = targetUos;
		this.slot = slot;
	}
}
