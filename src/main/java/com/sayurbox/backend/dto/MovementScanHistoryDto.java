package com.sayurbox.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovementScanHistoryDto {
    private String person;
    private String movementNumber;
    private String areaSource;
    private String areaDestination;
    private Long movedPallet;
    private Long movedContainer;
    private Long movedAt;
}
