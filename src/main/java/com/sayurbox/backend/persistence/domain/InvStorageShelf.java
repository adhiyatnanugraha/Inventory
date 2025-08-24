package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_storage_shelf")
public class InvStorageShelf extends BaseData {

	@Column(name = "id")
	private Long id;

	@Size(max = 100)
	@Column(name = "warehouse_uuid", length = 100)
	private String warehouseUuid;

	@Size(max = 10)
	@Column(name = "warehouse_code", length = 10)
	private String warehouseCode;

	@Size(max = 30)
	@Column(name = "warehouse_name", length = 30)
	private String warehouseName;

	@Size(max = 30)
	@Column(name = "shelf_code", length = 30)
	private String shelfCode;


	@Column(name = "area_id")
	private Long areaId;

	@Size(max = 30)
	@Column(name = "area_name", length = 30)
	private String areaName;

	@Size(max = 10)
	@Column(name = "aisle", length = 10)
	private String aisle;

	@Column(name = "shelf_level")
	private Integer level;

	@Size(max = 10)
	@Column(name = "bin", length = 10)
	private String bin;

	@Size(max = 10)
	@Column(name = "usage_status", length = 10)
	private String usageStatus;

	@Size(max = 10)
	@Column(name = "storage_condition", length = 10)
	private String storageCondition;

	@Column(name = "container_capacity")
	private Integer containerCapacity;

	@Column(name = "pallet_capacity")
	private Integer palletCapacity;

	@Column(name = "sequence_number")
	private Integer sequenceNumber;

	@Size(max = 20)
	@Column(name = "prefix_code", length = 20)
	private String prefixCode;

	@Column(name = "photo")
	private String photo;

	@Column(name = "is_active")
	private Boolean active = Boolean.TRUE;

	@Column(name = "use_container")
	private Boolean useContainer = Boolean.TRUE;

	@Column(name = "use_pallet")
	private Boolean usePallet = Boolean.TRUE;

}
