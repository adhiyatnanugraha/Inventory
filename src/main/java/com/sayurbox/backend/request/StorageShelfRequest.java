package com.sayurbox.backend.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sayurbox.backend.dto.DropdownValueDto;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class StorageShelfRequest extends BaseRequest {

    private DropdownValueDto warehouseId ;
    private DropdownValueDto areaId;
    private String aisle;
    private Integer level;
    private Integer containerCapacity;
    private Integer palletCapacity;
    private String code;
    private Boolean qrCode;
    private String  bin;
    private Boolean useContainer;
    private Boolean usePallet;

}
