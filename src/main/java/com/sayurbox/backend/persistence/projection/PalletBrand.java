package com.sayurbox.backend.persistence.projection;

import java.util.Date;

public interface PalletBrand {
    Long getId();
    String getPalletCode();
    String getStorageCondition();
    String getUsageStatus();
    String getTypeCode();
    String getTypeName();
    Date getUpdatedAt();
    Date getCreatedAt();
    String getPhoto();
}
