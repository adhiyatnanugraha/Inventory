package com.sayurbox.backend.persistence.projection;

import com.vladmihalcea.hibernate.type.json.JsonStringType;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import java.util.Date;
import java.util.List;
import java.util.Map;
@TypeDef(name = "json", typeClass = JsonStringType.class)
public interface LocationTaggingHistory {
    Long getId();
    Long getStagingJobLocationId();
    String getWarehouseUuid();
    String getTransactionNumber();
    Long getTotalPallet();
    Long getTotalContainer();
    Date getUpdatedAt();
    String getUpdatedBy();
    String getAreaSource();
    String getAreaDestination();
}
