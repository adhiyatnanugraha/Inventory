package com.sayurbox.backend.response;

import com.sayurbox.backend.dto.WarehousesDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class WarehousesResponse extends WmsResponse {
	private static final Long serialVersionUID = 8718039374744745563L;

	private List<WarehousesDto> data;
}
