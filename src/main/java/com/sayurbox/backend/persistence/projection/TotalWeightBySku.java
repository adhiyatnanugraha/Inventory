package com.sayurbox.backend.persistence.projection;

public interface TotalWeightBySku {
    String getSkuUuid();
    Double getTotalWeight();
    String getUom();
}
