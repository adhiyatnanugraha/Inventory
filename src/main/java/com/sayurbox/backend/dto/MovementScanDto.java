package com.sayurbox.backend.dto;


import com.sayurbox.backend.request.ScanItem;
import lombok.Data;
@Data
public class MovementScanDto {
    private Long jobId;
    private String warehouseUuid;
    private String codeTransaction;
    private ScanItem sourceScanItem;
    private ScanItem destinationScanItem;
    private String transactionStatus;
    private String transactionNumber;
}
