package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_in_transit_storage")
public class InvInTransitStorage extends BaseData {

    @Column(name = "storage_code")
    private String storageCode;

    @Column(name = "storage_id")
    private Long storageId;

    @Column(name = "storage_type")
    private String storageType;

    @Column(name = "previous_usage_status")
    private String previousUsageStatus;

    @Column(name = "staging_job_location_id")
    private Long stagingJobLocationId;

    @Column(name = "is_active")
    private Boolean isActive;

}
