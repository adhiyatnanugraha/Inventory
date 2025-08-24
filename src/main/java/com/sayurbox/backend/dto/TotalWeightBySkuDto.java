package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TotalWeightBySkuDto implements Serializable  {
    private String skuUuid;
    private Double totalWeight;
    private String uom;
    private List<TargetRepackDto> targetRepacks;

    public TotalWeightBySkuDto(String skuUuid, Double totalWeight, String uom) {
        this.skuUuid = skuUuid;
        this.totalWeight = totalWeight;
        this.uom = uom;
    }
}
