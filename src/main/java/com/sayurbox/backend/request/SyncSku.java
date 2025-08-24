package com.sayurbox.backend.request;

import lombok.Data;

import java.util.Date;

@Data
public class SyncSku {
    private String warehouseUuid;
    private String skuUuid;
    private String supplierUuid;
    private Double quantity;
    private String reason;
    private String uom;
    private Date expiryDate;
}
