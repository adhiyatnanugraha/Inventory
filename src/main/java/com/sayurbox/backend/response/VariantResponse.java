package com.sayurbox.backend.response;

import com.sayurbox.backend.dto.VariantDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class VariantResponse extends WmsResponse {
	private VariantDto data;
}
