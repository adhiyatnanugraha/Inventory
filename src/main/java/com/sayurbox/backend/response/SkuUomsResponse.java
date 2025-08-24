package com.sayurbox.backend.response;

import com.sayurbox.backend.dto.SkuUomsDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class SkuUomsResponse extends WmsResponse {
    private List<SkuUomsDto> data;
}
