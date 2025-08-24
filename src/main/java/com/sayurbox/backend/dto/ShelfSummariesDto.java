package com.sayurbox.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShelfSummariesDto {
    private Long id;
    private String shelfCode;
    private String code;
    private String storageCondition;
    private String usageStatus;
    private DropdownValueDto warehouse;
    private DropdownValueDto area;
    private Integer age;
    private Long lastUpdate;
    private Boolean useContainer;
    private Boolean usePallet;
}
