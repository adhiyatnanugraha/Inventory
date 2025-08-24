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
@Entity(name = "inv_properties")
public class InvProperty extends BaseData {

	@NotNull
	private String name;

	@NotNull
	private String value;

	@Column(name = "is_active")
    private Boolean isActive;
}
