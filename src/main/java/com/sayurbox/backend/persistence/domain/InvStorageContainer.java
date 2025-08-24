package com.sayurbox.backend.persistence.domain;

import lombok.*;
import lombok.extern.slf4j.Slf4j;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Slf4j
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_storage_container")
public class InvStorageContainer extends BaseData {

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
	@Column(name = "container_code", length = 30)
	private String containerCode;

	@Column(name = "brand_type_id")
	private Long brandType;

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

	@Column(name = "lid_container")
	private Boolean lidContainer = Boolean.FALSE;


}
