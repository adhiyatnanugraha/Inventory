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
public class InvWarehouseAreaDto implements Serializable {
    private static final long serialVersionUID = 3182587295771987591L;
    private Long id;
    private String warehouseCode;
    private String areaName;
    private Integer typeId;
    private List<String> ossStorageTypes;

    public InvWarehouseAreaDto(Long id, String warehouseCode, String areaName, Integer typeId) {
        this.id = id;
        this.warehouseCode = warehouseCode;
        this.areaName = areaName;
        this.typeId = typeId;
    }

}
