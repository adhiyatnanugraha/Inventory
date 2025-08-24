package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkuPoViewDto implements Serializable {
	private static final long serialVersionUID = 3182587295771987591L;

	private String inboundDate;
	private String unitOfMeassures;
	private String initialWeight;


	public SkuPoViewDto(String inboundDate,String unitOfMeassures,String initialWeight){
		this.inboundDate = inboundDate;
		this.unitOfMeassures = unitOfMeassures;
		this.initialWeight = initialWeight;

	}
}
