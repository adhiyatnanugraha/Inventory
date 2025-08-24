package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContainerSummariesDto {
    private Long id;
    private String containerCode;
    private String code;
    private String storageCondition;
    private String usageStatus;
    private String storageType;
    private Boolean temporary;
    private DropdownValueDto brand;
    private DropdownValueDto type;
    private DropdownValueDto color;
    private DropdownValueDto size;
    private String photo;
    private Long lastUpdate;
    private Integer age;
    private Boolean lidContainer;

}
