package com.sayurbox.backend.persistence.domain;

import lombok.*;
import lombok.extern.slf4j.Slf4j;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.Size;

@Slf4j
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_location_tagging")
public class InvLocationTagging extends BaseData {

	@Column(name = "id")
	private Long id;

	@Column(name = "qty")
	private Double qty;

	@Size(max = 30)
	@Column(name = "uom", length = 30)
	private String uom;

	@Column(name = "container_id")
	private Long container;

	@Column(name = "pallet_id")
	private Long pallet;

	@Column(name = "shelf_id")
	private Long shelf;

	@Column(name = "summaries_id")
	private Long summaries;

	@Column(name = "area_id")
	private Long areaId;

	@Column(name = "is_active")
	private Boolean isActive;


}
