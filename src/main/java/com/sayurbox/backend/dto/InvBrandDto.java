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
public class InvBrandDto extends OssBaseDto {
	private String brandName;
	private String brandCode;
	private String photo;
	private Double weight;
	private String storageType;
	private String color;
	private String colorCode;
	private String size;
	private String sizeCode;
	private String prefixCode;
}
