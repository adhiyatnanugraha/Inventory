package com.sayurbox.backend.response;

import com.sayurbox.backend.dto.PackSizeDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PackSizeResponse extends WmsResponse {
	private List<PackSizeDto> data;
}
