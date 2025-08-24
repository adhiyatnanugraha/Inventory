package com.sayurbox.backend.persistence.domain;


import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_location_tagging_history")
public class InvLocationTaggingHistory extends BaseData{

    @Column(name = "warehouse_uuid")
    private String warehouseUuid;

    @Column(name = "code_transaction")
    private String codeTransaction;

    @Column(name = "staging_job_location_id")
    private Long stagingJobLocationId;

    @Column(name = "is_active")
    private Boolean isActive;



}
