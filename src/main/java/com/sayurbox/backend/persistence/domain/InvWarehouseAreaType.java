package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_warehouse_area_type")
public class InvWarehouseAreaType extends BaseData {	

	@Size(max=20)
	@Column(name="type",length =20 )
	private String typeName;

}
