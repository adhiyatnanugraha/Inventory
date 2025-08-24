package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DropdownValueDto implements Serializable {
	private String label;
	private String value;

	public DropdownValueDto(String label, String value) {
		this.label = label;
		this.value = value;
	}
}
