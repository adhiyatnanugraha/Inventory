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
public class WarehousesDto extends OssBaseDto {

	private String name;
	private String code;
	private String description;
	private String address;
	private String phone;
	private String warehouseTypeId;
	private String warehouseTypeName;

	public WarehousesDto(String id, String code, String name, String warehouseTypeName) {
		super.setId(id);
		this.name = name;
		this.code = code;
		this.warehouseTypeName = warehouseTypeName;
	}
}
