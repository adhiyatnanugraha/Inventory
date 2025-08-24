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
@Table(name = "inv_staging_location")
public class InvStagingLocation extends BaseData{
    @Column(name = "code_transaction")
    private String codeTransaction;

    @Column(name = "job_id")
    private Long jobId;

    @Column(name = "shelf_source")
    private Long shelfSource;

    @Column(name = "pallet_source")
    private Long palletSource;

    @Column(name = "container_source")
    private Long containerSource;

    @Column(name = "free_container_source")
    private Long freeContainerSource;

    @Column(name = "summaries_source")
    private Long summariesSource;

    @Column(name = "area_shelf_source")
    private Long areaShelfSource;

    @Column(name = "area_pallet_source")
    private Long areaPalletSource;

    @Column(name = "area_container_source")
    private Long areaContainerSource;

    @Column(name = "area_free_container_source")
    private Long areaFreeContainerSource;

    @Column(name = "shelf_destination")
    private Long shelfDestination;

    @Column(name = "pallet_destination")
    private Long palletDestination;

    @Column(name = "container_destination")
    private Long containerDestination;

    @Column(name = "free_container_destination")
    private Long freeContainerDestination;

    @Column(name = "summaries_destination")
    private Long summariesDestination;

    @Column(name = "area_shelf_destination")
    private Long areaShelfDestination;

    @Column(name = "area_pallet_destination")
    private Long areaPalletDestination;

    @Column(name = "area_container_destination")
    private Long areaContainerDestination;

    @Column(name = "area_free_container_destination")
    private Long areaFreeContainerDestination;


    @Column(name = "area_destination")
    private Long areaDestination;

    @Column(name = "qty")
    private Double qty;

    @Column(name = "uom")
    private String uom;

    @Column(name = "is_completed")
    private Boolean isCompleted;

    @Column(name = "is_active")
    private Boolean isActive;


}
