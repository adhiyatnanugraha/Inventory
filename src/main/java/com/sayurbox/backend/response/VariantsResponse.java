package com.sayurbox.backend.response;

import com.sayurbox.backend.dto.VariantDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class VariantsResponse extends WmsResponse {
	private List<VariantDto> data;
}
