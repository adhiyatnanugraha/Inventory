package com.sayurbox.backend.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.sayurbox.backend.dto.WmsUserDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class WmsUserResponse extends WmsResponse {
	private static final Long serialVersionUID = -6770867602771212489L;

	@JsonProperty("data")
	private List<WmsUserDto> userData;
}
