package com.sayurbox.backend.persistence.projection;

import java.util.Date;

public interface SyncItem {
    String getSkuUuid();
    String getSupplierUuid();
    String getUom();
    Date getExpiryDate();
    Double getQuantity();
    String getWarehouse();
}






