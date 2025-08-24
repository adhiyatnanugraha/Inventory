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
@Table(name = "inv_storage_pallet")
public class InvStoragePallet extends BaseData {

	@Column(name = "id")
	private Long id;

	@Column(name = "warehouse_uuid")
	private String warehouseUuid;

	@Size(max = 10)
	@Column(name = "warehouse_code", length = 10)
	private String warehouseCode;

	@Size(max = 30)
	@Column(name = "warehouse_name", length = 30)
	private String warehouseName;

	@Size(max = 30)
	private String palletCode;


	@Column(name = "brand_type_id")
	private Long brandTypeId;

	@Size(max = 10)
	@Column(name = "usage_status", length = 10)
	private String usageStatus;

	@Size(max = 10)
	@Column(name = "storage_condition", length = 10)
	private String storageCondition;

	@Column(name = "sequence_number")
	private Integer sequenceNumber;

	@Size(max = 20)
	@Column(name = "prefix_code", length = 20)
	private String prefixCode;

	@Column(name = "is_active")
	private boolean active = Boolean.TRUE;

}
