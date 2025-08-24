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
@Table(name = "inv_warehouse_area")
public class InvWarehouseArea extends BaseData {

	public InvWarehouseArea(Long id) {
		super.setId(id);
	}

	@Size(max = 50)
	@Column(name = "warehouse_uuid", length = 50)
	private String warehouseUuid;

	@Size(max = 20)
	@Column(name = "warehouse_code", length = 20)
	private String warehouseCode;

	@Size(max = 50)
	@Column(name = "area_name", length = 50)
	private String areaName;


	@Column(name = "type_id")
	private Integer typeId;

	@Column(name = "is_active")
	private boolean active = Boolean.TRUE;

}
