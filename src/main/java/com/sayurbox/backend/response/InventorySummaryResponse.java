package com.sayurbox.backend.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InventorySummaryResponse extends GenericResponse {
	private Integer recordCount;

	public InventorySummaryResponse(Boolean isSuccess, String message, Integer recordCount) {
		super(isSuccess, message);
		this.recordCount = recordCount;
	}
}
