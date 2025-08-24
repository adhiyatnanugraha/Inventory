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
public class SkuSearchDto implements Serializable {
	private String skuUuid;
	private String skuNumber;
	private String skuName;
	private String warehouseId;
	private String unitOfMeassures;
	private String uom;
	private String originalUom;
	private String totalQty;
	private String photo;
	private String category;
	private Double packSize;
	private Boolean isActive;
	private List<TargetRepackProgressDto> targetRepackProgress;
	private List<TargetMovementProgressDto> targetMovementProgress;

	public SkuSearchDto(String skuUuid, String skuNumber, String skuDescription, String warehouseId,
						String uom, String originalUom, String totalWeight, String photo, Boolean isActive) {
		this.skuUuid = skuUuid;
		this.skuNumber = skuNumber;
		this.skuName = skuDescription;
		this.warehouseId = warehouseId;
		this.unitOfMeassures = uom;
		this.uom = uom;
		this.originalUom = originalUom;
		this.totalQty = totalWeight;
		this.photo = photo;
		this.isActive = isActive;
	}

	public SkuSearchDto(String skuUuid, String skuNumber, String skuDescription, String warehouseId,
						String uom, String originalUom, String totalWeight, String photo, String category, Double packSize, Boolean isActive) {
		this.skuUuid = skuUuid;
		this.skuNumber = skuNumber;
		this.skuName = skuDescription;
		this.warehouseId = warehouseId;
		this.unitOfMeassures = uom;
		this.uom = uom;
		this.originalUom = originalUom;
		this.totalQty = totalWeight;
		this.photo = photo;
		this.category = category;
		this.packSize = packSize;
		this.isActive = isActive;
	}

	public SkuSearchDto(String skuUuid, String skuNumber, String skuDescription, String warehouseId,
						String uom, String originalUom, String totalWeight, String photo,
						List<TargetRepackProgressDto> targetRepackProgress, List<TargetMovementProgressDto> targetMovementProgress, Boolean isActive) {
		this.skuUuid = skuUuid;
		this.skuNumber = skuNumber;
		this.skuName = skuDescription;
		this.warehouseId = warehouseId;
		this.unitOfMeassures = uom;
		this.uom = uom;
		this.originalUom = originalUom;
		this.totalQty = totalWeight;
		this.photo = photo;
		this.targetRepackProgress = targetRepackProgress;
		this.targetMovementProgress = targetMovementProgress;
		this.isActive = isActive;
	}

	public SkuSearchDto(String skuUuid, String skuNumber, String skuDescription, String warehouseId,
						String uom, String originalUom, String totalWeight, String photo, String category, Double packSize,
						List<TargetRepackProgressDto> targetRepackProgress, List<TargetMovementProgressDto> targetMovementProgress, Boolean isActive) {
		this.skuUuid = skuUuid;
		this.skuNumber = skuNumber;
		this.skuName = skuDescription;
		this.warehouseId = warehouseId;
		this.unitOfMeassures = uom;
		this.uom = uom;
		this.originalUom = originalUom;
		this.totalQty = totalWeight;
		this.photo = photo;
		this.category = category;
		this.packSize = packSize;
		this.targetRepackProgress = targetRepackProgress;
		this.targetMovementProgress = targetMovementProgress;
		this.isActive = isActive;
	}
}
