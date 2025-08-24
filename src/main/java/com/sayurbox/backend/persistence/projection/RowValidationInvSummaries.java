package com.sayurbox.backend.persistence.projection;

import java.util.Date;

public interface RowValidationInvSummaries {
    String getWmsPoSkuCode();
    String getSupplierUuid();
    String getSupplierName();
    Date getExpiryDate();
    Date getInboundDate();
    String getUom();
    String getPhotos();
}






