package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.Size;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_sync_history_details")
public class InvSyncHistoryDetail extends BaseData {
    @Column(name = "history_id")
    private Long historyId;

    @Size(max = 100)
    @Column(name = "sku_uuid", length = 100)
    private String skuUuid;

    @Size(max = 100)
    @Column(name = "sku_number", length = 100)
    private String skuNumber;

    @Size(max = 100)
    @Column(name = "sku_description", length = 100)
    private String skuDescription;

    @Size(max = 100)
    @Column(name = "supplier_name", length = 100)
    private String supplierName;

    @Column(name = "result")
    private Boolean result;

    @Size(max = 500)
    @Column(name = "reason", length = 100)
    private String reason;
}
