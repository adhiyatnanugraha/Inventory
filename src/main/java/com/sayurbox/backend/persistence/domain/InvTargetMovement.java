package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_target_movement")
public class InvTargetMovement extends BaseData {
	@Size(max = 100)
	@Column(name = "warehouse", length = 100)
	private String warehouse;

	@Size(max = 100)
	@Column(name = "sku_uuid", length = 100)
	private String skuUuid;

	@Size(max = 100)
	@Column(name = "sku_name", length = 100)
	private String skuName;

	@Temporal(TemporalType.DATE)
	@Column(name="target_date")
	private Date targetDate;

	@Column(name = "total_move")
	private Double totalMove;

	@Column(name = "target_uos")
	private Integer targetUos;
}
