package com.sayurbox.backend.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sayurbox.backend.dto.SkuSummariesDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class SkuSummariesResponse extends SearchResponse {

	private static final Long serialVersionUID = 8718039374744745563L;

	@JsonProperty("data")
	private List<SkuSummariesDto> skuData;

}
