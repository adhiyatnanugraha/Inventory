package com.sayurbox.backend.persistence.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.*;
import java.io.Serializable;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static com.sayurbox.backend.util.Constants.CREATED_BY_SYSTEM;

@Data
@MappedSuperclass
@EqualsAndHashCode(callSuper = false)
public class BaseData extends JsonEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "created_by", insertable = true, updatable = false)
    private String createdBy;

    @Column(name = "created_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = false)
    private Date createdAt;

    @Column(name = "updated_by", insertable = true, updatable = true)
    private String updatedBy;

    @Column(name = "updated_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP", insertable = true, updatable = true)
    private Date updatedAt;

    @PrePersist
    protected void prePersist() {
        this.createdBy = this.createdBy == null || this.createdBy.trim().length() == 0 ? CREATED_BY_SYSTEM : this.createdBy;
        this.createdAt = new Date();

        this.updatedBy = this.updatedBy == null || this.updatedBy.trim().length() == 0 ? CREATED_BY_SYSTEM : this.updatedBy;
        this.updatedAt = new Date();
    }

    @PreUpdate
    protected void preUpdate() {
        this.updatedBy = this.updatedBy == null || this.updatedBy.trim().length() == 0 ? CREATED_BY_SYSTEM : this.updatedBy;
        this.updatedAt = new Date();
    }

    protected Date removeTimeFromDate(Date date) {
        var cal = Calendar.getInstance(TimeZone.getTimeZone(ZoneId.systemDefault()));
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}
