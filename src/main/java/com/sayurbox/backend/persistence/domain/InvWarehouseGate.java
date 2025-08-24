package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.Table;
import javax.persistence.ManyToOne;
import javax.persistence.JoinColumn;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_warehouse_gate"
		, indexes = {
		@Index(name = "warehouse_area_id", columnList = "warehouse_area_id", unique = false)
}
)
public class InvWarehouseGate extends BaseData {	

	@Size(max=50)
	@Column(name="gate",length =50 )
	private String gate;

	@ManyToOne
	@JoinColumn(name="warehouse_area_id", referencedColumnName = "id" )
	private InvWarehouseArea warehouseAreaId;
}
