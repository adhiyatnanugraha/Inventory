package com.sayurbox.backend.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationSkuSummariesScanDto {
    private String skuUuid;
    private String skuNumber;
    private String skuDescription;
    private String wmsPoSkuCode;
    private Long summariesId;
    private Long expiryDate;
    private Double initialWeight;
    private String supplierName;
    private String uom;
    private String itemType;
    private Long areaId;
    private String areaName;
    private String fromContainer;
    private Long fromContainerId;


}
