package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkuSummariesDto extends OssBaseDto {

	private String skuNumber;
	private String skuDescription;

	private String variantId;
	
	private String subVariantId;

	private String labelId;
	
	private String packSizeId;
	
	private String storageTypeId;
	
	private String imageMd;
	private String imageSm;
	private String imageLg;

	private Double converter;

	private String uom;

	private String categoryId;

	private String categoryName;

	private Double quantity;

	private Boolean hasExpiryDate;

	private Double parentToChildMultiplier;

	private String uomCode;
	private String relationshipType;
	private Boolean isActive;
	private String skuBarCode;
}
