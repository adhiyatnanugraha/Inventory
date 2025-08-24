package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TargetRepackProgressDto implements Serializable {
    private Integer totalPack;
    private Integer totalUom;
    private String slot;
    public TargetRepackProgressDto(Integer totalPack, Integer totalUom, String slot) {
        this.totalPack = totalPack;
        this.totalUom = totalUom;
        this.slot = slot;
    }
}
