package com.sayurbox.backend.request;


import com.sayurbox.backend.dto.LocationSkuSummariesScanDto;
import lombok.Data;

import java.util.List;

@Data
public class StorageScan {

    private Long id;
    private Long summariesId;
    private Long areaId;
    private String areaName;
    private String itemType;
    private String usageStatus;
    private Double qty;
    private String code;
    private String uom;
    private String fromContainerCode;
    private Long fromContainerId;
    private Long fromContainerAreaId;
    private String fromContainerAreaName;
    private List<LocationSkuSummariesScanDto> skuList;
}
