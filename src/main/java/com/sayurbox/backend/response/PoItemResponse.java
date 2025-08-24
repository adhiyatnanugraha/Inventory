package com.sayurbox.backend.response;

import com.sayurbox.backend.dto.PoSummariesDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PoItemResponse extends WmsResponse {
	private static final Long serialVersionUID = 8718039374744745563L;

	private PoSummariesDto data;
}
