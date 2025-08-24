package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_brand_type")
public class InvBrandType extends BaseData {

	@Size(max = 30)
	@Column(name = "brand_name", length = 30)
	private String brandName;

	@Size(max = 10)
	@Column(name = "brand_code", length = 10)
	private String brandCode;

	@Size(max = 30)
	@Column(name = "type_name", length = 30)
	private String typeName;

	@Size(max = 10)
	@Column(name = "type_code", length = 10)
	private String typeCode;


	@Column(name = "photo")
	private String photo;

	@Column(name = "weight")
	private Double weight;

	@Size(max = 10)
	@Column(name = "storage_type", length = 10)
	private String storageType;

	@Size(max = 20)
	@Column(name = "color", length = 20)
	private String color;

	@Size(max = 5)
	@Column(name = "color_code", length = 5)
	private String colorCode;

	@Size(max = 20)
	@Column(name = "size", length = 20)
	private String size;

	@Size(max = 5)
	@Column(name = "size_code", length = 5)
	private String sizeCode;

	@Size(max = 20)
	@Column(name = "prefix_code", length = 20)
	private String prefixCode;
}
