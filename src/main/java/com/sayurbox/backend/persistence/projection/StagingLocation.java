package com.sayurbox.backend.persistence.projection;

import java.util.Date;

public interface StagingLocation {
    Long getId();
    String codeTransaction();
    Long jobId();
    String getUom();
    Double getQty();
    Long getSummaries();
    String getSkuUuid();
    String getWmsPoSkuCode();
    String getSupplierName();
    Date getExpiryDate();
    Long getAreaShelfId();
    Long getAreaPalletId();
    Long getAreaContainerId();
    Long getAreaFreeContainerId();
    Long getShelfId();
    String getShelfCode();
    String getShelfUsageStatus();
    Date getShelfUpdatedAt();
    Long getPalletId();
    String getPalletCode();
    String getPalletUsageStatus();
    Date getPalletUpdatedAt();
    Long getContainerId();
    String getContainerCode();
    String getContainerUsageStatus();
    Date getContainerUpdatedAt();
    Long getFreeContainerId();
    String getFreeContainerCode();
    String getFreeContainerUsageStatus();
    Date getFreeContainerUpdatedAt();





}
