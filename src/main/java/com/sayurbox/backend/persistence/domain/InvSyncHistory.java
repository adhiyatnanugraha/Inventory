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
@Entity(name = "inv_sync_history")
public class InvSyncHistory extends BaseData {

	@Size(max = 100)
	@Column(name = "warehouse", length = 100)
	private String warehouse;

	@Size(max = 50)
	@Column(name = "module", length = 50)
	private String module;

	@Column(name = "response_message")
	private String responseMessage;

	@Column(name = "result")
	private Boolean result;

}
