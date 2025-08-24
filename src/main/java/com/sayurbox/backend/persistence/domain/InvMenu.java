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
@Entity(name = "inv_menu")
public class InvMenu extends BaseData {

	@Size(max=50)
	@Column(name="menu_code",length =50 )
	private String menuCode;
		
	@Size(max=50)
	@Column(name="menu_name",length =50 )
	private String menuName;

	@Column(name="is_active")
	private Integer isActive;


}
