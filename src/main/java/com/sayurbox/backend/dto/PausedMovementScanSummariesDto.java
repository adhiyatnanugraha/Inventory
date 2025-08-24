package com.sayurbox.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PausedMovementScanSummariesDto {
    private Long jobId;
    private String lastMember;
    private String movementNumber;
    private Long totalContainer;
    private Long pausedAt;
    private String areaSource;
    private String areaDestination;
}
