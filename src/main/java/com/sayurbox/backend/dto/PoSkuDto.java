package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PoSkuDto implements Serializable {
	private String skuUuid;
	private Integer skuNumber;
	private String skuName;
	private String warehouseId;
	private String unitOfMeassures;
	private String totalQty;
	private String photo;
	private String originalUom;
	private List<PoInboundWeightDto> poList;
}
