package com.sayurbox.backend.persistence.projection;

public interface LocationScan {
    Long getId();
    String getCode();
    String getParentCode();
    Long getAreaId();
    String getAreaName();
    Long getSummariesId();
    String getUom();
}
