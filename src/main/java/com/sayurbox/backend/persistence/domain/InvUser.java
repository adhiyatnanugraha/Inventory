package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_user")
public class InvUser extends BaseData {

	@NotNull
	@Column(unique = true)
	private String email;

	@NotNull
	private String role;


}
