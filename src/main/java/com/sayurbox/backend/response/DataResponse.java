package com.sayurbox.backend.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DataResponse extends GenericResponse {
	private static final Long serialVersionUID = 5730839013723623021L;
	
	private Object data;
	private Boolean isSubmitted = null;

	public DataResponse(Boolean isSuccess, Object data) {
		super(isSuccess, null);
		this.data = data;
	}

	public DataResponse(Boolean isSuccess, Object data, String message) {
		super(isSuccess, message);
		this.data = data;
	}

	public DataResponse(Boolean isSuccess, Object data, String message, Boolean isSubmitted) {
		super(isSuccess, message);
		this.data = data;
		this.isSubmitted = isSubmitted;
	}
}
