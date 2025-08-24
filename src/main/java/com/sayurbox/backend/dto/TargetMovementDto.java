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
public class TargetMovementDto implements Serializable {
	private String warehouse;
	private String skuUuid;
	private String skuName;
	private Date targetDate;
	private Integer targetUos;
	private Double totalMove;

	public TargetMovementDto(String warehouse, String skuUuid, String skuName, Date targetDate, Integer targetUos, Double totalMove) {
		this.warehouse = warehouse;
		this.skuUuid = skuUuid;
		this.skuName = skuName;
		this.targetDate = targetDate;
		this.targetUos = targetUos;
		this.totalMove = totalMove;
	}
}
