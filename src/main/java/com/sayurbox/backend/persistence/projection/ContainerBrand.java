package com.sayurbox.backend.persistence.projection;

import java.util.Date;

public interface ContainerBrand {
     Long getId();
     String getContainerCode();
     String getStorageCondition();
     String getUsageStatus();
     String getBrandCode();
     String getBrandName();
     String getTypeCode();
     String getTypeName();
     String getColorCode();
     String getColor();
     String getSizeCode();
     String getSize();
     Date getUpdatedAt();
     Date getCreatedAt();
     String getPhoto();
     boolean getLidContainer();
}
