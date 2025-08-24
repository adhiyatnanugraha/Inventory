package com.sayurbox.backend.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PalletSummariesDto {
    private Long id;
    private String palletCode;
    private String code;
    private String storageCondition;
    private String usageStatus;
    private String storageType;
    private DropdownValueDto type;
    private String photo;
    private Long lastUpdate;
    private Integer age;
}
