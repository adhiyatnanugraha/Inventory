package com.sayurbox.backend.persistence.domain;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Entity(name = "inv_code_description")
public class InvCodeDescription extends BaseData {

	@Column(name = "type_key")
    private String typeKey;

    @Column(name = "code")
    private String code;
    
    @Column(name = "description")
    private String description;

}
