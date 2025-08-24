package com.sayurbox.backend.persistence.projection;

import java.util.Date;

public interface PoBySkuId {
    String getWmsPoSkuCode();
    String getSkuUuid();
    Date getInboundDate();
    Double getInitialWeight();
    String getUom();
    Date getExpiryDate();
    String getSupplierId();
    String getSupplierName();
    String getCodeGrade();
    Double getInboundQty();
    Integer getTotalPack();
}
