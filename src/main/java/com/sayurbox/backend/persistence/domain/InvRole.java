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
@Entity(name = "inv_role")
public class InvRole extends BaseData {
	
	@NotNull
	@Size(max=11)
	@Column(name="code", length= 11)	
	private String code;
	
	@Size(max=20)
	@Column(name="role",length =20 )
	private String role;
		
}
