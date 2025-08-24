package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PoInboundWeightDto implements Serializable {
	private Long expiryDate;
	private Long inboundDate;
	private String supplierId;
	private String supplierName;
	private String wmsPoSkuCode;
	private Double initialWeight;
	private Double inboundQty;
	private String codeGrade;
	private Boolean edit;
	private Boolean isSubmitted;
	private List<PoItemWeightDto> itemList;
}
