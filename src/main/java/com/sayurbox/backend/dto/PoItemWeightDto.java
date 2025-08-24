package com.sayurbox.backend.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
public class PoItemWeightDto implements Serializable {
	private DropdownValueDto grade;
	private Double qty;
	private Double qtyUos;
	private Double qtyPackSize;
	private Double qtyToCompare;
	private DropdownValueDto ripeness;
	private DropdownValueDto codeOutbound;
	private DropdownValueDto codeInbound;
	private DropdownValueDto slot;
	private DropdownValueDto reason;
	private Integer pack;
	private String note;
	private String uom;
	private String newUom;
	private String uploadPhoto;
	private DropdownValueDto wasteType;
	private Boolean isSuccess = Boolean.TRUE;
	private Integer errorCode = 0;
	private String message;
	private Long expiryDate;

	// for display purpose
	private String skuNumber;
	private String areaName;
	private String areaSource;
	private String warehouseCode;
	private String expiryDateText;
	private String areaNameDestination;
	private String warehouseCodeSource;
	private String warehouseCodeDestination;
}
