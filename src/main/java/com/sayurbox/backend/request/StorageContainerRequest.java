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
public class StorageContainerRequest extends BaseRequest {

    private DropdownValueDto warehouseId ;
    private DropdownValueDto brand;
    private DropdownValueDto type;
    private DropdownValueDto color;
    private DropdownValueDto size;
    private Boolean temporaryContainer;
    private Boolean lidContainer;
    private Double qty;

}
