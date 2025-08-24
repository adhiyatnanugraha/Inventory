package com.sayurbox.backend.dto;

import com.sayurbox.backend.persistence.projection.LocationSkuSummariesScan;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationScanDto {
    private Long id;
    private String code;
    private String parentCode;
    private String itemType;
    private Long areaId;
    private String areaName;
    private String uom;
    private List<LocationSkuSummariesScanDto> skuList;
    private String usageStatus;
    private Long lastUpdate;
}
