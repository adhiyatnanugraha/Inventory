package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
//@Entity(name = "wms_user")
public class User extends BaseData {

	@NotNull
	@Column(unique = true)
	private String email;
	
	@NotNull
	private String role;
	
	@Column(name = "warehouse_code")
	private String warehouseCode;

    @Column(name = "is_active")
    private Boolean isActive;

}
