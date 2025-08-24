package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvCodeDescriptionDto extends BaseDomainDto {
    private static final Long serialVersionUID = 3182587295771987591L;

    private String typeKey;
    private String code;
    private String description;

    public InvCodeDescriptionDto(String typeKey, String code, String description) {
        this.typeKey = typeKey;
        this.code = code;
        this.description = description;
    }

}
