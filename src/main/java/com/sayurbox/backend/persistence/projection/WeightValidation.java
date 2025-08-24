package com.sayurbox.backend.persistence.projection;

import java.util.Date;

public interface WeightValidation {
    String getWmsPoSkuCode();
    String getSkuUuid();
    String getCodeGrade();
    Date getExpiryDate();
    Double getInitialWeight();
    Double getQty();
    Integer getValid();
}