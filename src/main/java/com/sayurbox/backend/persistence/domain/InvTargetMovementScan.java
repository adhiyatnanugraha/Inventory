package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.Size;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_target_movement_scan")
public class InvTargetMovementScan extends BaseData {

    @Size(max = 100)
    @Column(name = "warehouse", length = 100)
    private String warehouse;

    @Size(max = 100)
    @Column(name = "sku_number", length = 100)
    private String skuNumber;

    @Size(max = 100)
    @Column(name = "sku_uuid", length = 100)
    private String skuUuid;

    @Size(max = 100)
    @Column(name = "sku_name", length = 100)
    private String skuName;

    @Size(max = 100)
    @Column(name = "category_id", length = 100)
    private String categoryId;

    @Size(max = 100)
    @Column(name = "category_name", length = 100)
    private String categoryName;

    @Temporal(TemporalType.DATE)
    @Column(name="target_date")
    private Date targetDate;

    @Column(name = "total_move")
    private Double totalMove;

    @Column(name = "target_uos")
    private Long targetUos;

    @Column(name = "area_source")
    private Long areaSource;

    @Column(name = "area_destination")
    private Long areaDestination;

    @Column(name = "is_active")
    private Boolean isActive;
}
