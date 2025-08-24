package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_warehouse_area_storage_mapping")
public class InvWarehouseAreaStorage extends BaseData {

    @ManyToOne
    @JoinColumn(name = "inv_warehouse_area_id")
    private InvWarehouseArea area;

    @Size(max = 100)
    @Column(name = "oss_storage_area_uuid", length = 100)
    private String ossStorageAreaUuid;

    @Column(name = "is_active")
    private boolean active = Boolean.TRUE;

}
