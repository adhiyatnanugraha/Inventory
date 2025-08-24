package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StockTransferItem implements Serializable {
    private Integer id;
    private String poSkuCode;
    private String skuNumber;
    private String skuUuid;
    private String warehouseSource;
    private String areaSource;
    private Double weight;
}
