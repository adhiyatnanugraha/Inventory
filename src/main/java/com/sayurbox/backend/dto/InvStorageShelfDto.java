package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(callSuper=false)
public class InvStorageShelfDto extends BaseDomainDto{

    private String warehouseUuid;
    private String warehouseName;
    private String warehouseCode;
    private String shelfCode;
    private String code;
    private String usageStatus;
    private String storageCondition;
    private String storageType;
    private String aisle;
    private Integer level;
    private String bin;
    private Integer containerCapacity;
    private Integer palletCapacity;
    private Boolean useContainer;
    private Boolean usePallet;
    private String photo;
    private String area;
}
