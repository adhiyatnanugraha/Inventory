package com.sayurbox.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TargetMovementScanDto {

    private String warehouse;
    private String skuNumber;
    private String skuUuid;
    private String skuName;
    private String categoryId;
    private String categoryName;
    private Date targetDate;
    private Long targetUos;
    private Double totalMove;
    private Long areaSource;
    private Long areaDestination;
}
