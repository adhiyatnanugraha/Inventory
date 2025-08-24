package com.sayurbox.backend.persistence.projection;

import java.util.Date;

public interface LocationSkuSummariesScan {
    Long getId();
    String getSkuUuid();
    String getSupplierName();
    String getWmsPoSkuCode();
    Date getExpiryDate();
    Double getQty();
    String getUom();
}
