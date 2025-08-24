package com.sayurbox.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TargetMovementScanSummariesDto {
    private Long id;
    private String grade;
    private String skuNumber;
    private String skuCategory;
    private Double totalMovement;
    private Double targetRemaining;
    private Double targetMovement;
    private Double moved;
    private String areaSource;
    private String areaDestination;
    private String status;
}
