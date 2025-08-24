package com.sayurbox.backend.persistence.domain;

import com.vladmihalcea.hibernate.type.json.JsonStringType;
import lombok.*;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import javax.persistence.*;
import java.util.Date;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity
@Table(name = "inv_staging_job_location")
@TypeDef(name = "json", typeClass = JsonStringType.class)
public class InvStagingJobLocation extends BaseData{

    @Column(name="warehouse_uuid")
    private String warehouseUuid;

    @Column(name="code_transaction")
    private String codeTransaction;

    @Column(name="transaction_number")
    private String transactionNumber;

    @Column(name="transaction_status")
    private String transactionStatus;

    @Type(type = "json" )
    private Map<String, Object> area;

    @Column(name = "total_container")
    private Long totalContainer;

    @Column(name = "total_pallet")
    private Long totalPallet;

    @Column(name="paused_at")
    private Date pausedAt;

    @Column(name = "is_active")
    private Boolean isActive;



}
