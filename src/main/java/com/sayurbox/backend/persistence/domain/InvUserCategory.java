package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_user_category_access")
public class InvUserCategory extends BaseData {

	@ManyToOne
	@JoinColumn(name = "id_user")
	private InvUser user;

	@Size(max = 100)
	@Column(name = "category_uuid",length = 100)
	private String categoryUuid;

	@Column(name = "category_name",length = 100)
	private String categoryName;

}
