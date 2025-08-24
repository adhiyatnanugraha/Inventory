package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_user_menu_access")
public class InvMenuAccess extends BaseData {	
	
	@NotNull
	@Column(name="id_user", length= 11)
	private Long userId;
	
	@NotNull
	@Size(max = 50)
	@Column(name="menu_code",length = 50)
	private String menuCode;
		
}
