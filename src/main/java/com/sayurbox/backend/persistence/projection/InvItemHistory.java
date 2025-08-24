package com.sayurbox.backend.persistence.projection;

import java.util.Date;

public interface InvItemHistory {
    String getWmsPoSkuCode();
    String getWarehouseSource();
    String getWarehouseDestination();
    Long getAreaSource();
    Long getAreaDestination();
    String getSkuUuid();
    String getSupplierUuid();
    String getSupplierName();
    String getCodeGrade();
    Integer getRipenessLevel();
    Date getExpiryDate();
    Date getInboundDate();
    String getUom();
    Double getQty();
    Integer getPack();

}






