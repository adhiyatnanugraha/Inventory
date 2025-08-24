package com.sayurbox.backend.response;

import com.sayurbox.backend.dto.WarehousesDto;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WarehouseResponse extends WmsResponse {
    private WarehousesDto data;
}
