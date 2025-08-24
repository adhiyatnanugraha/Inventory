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
public class TargetMovementProgressDto implements Serializable {
    private Double totalMove;
    private Integer totalUos;
    public TargetMovementProgressDto(Double totalMove,Integer totalUos) {
        this.totalMove = totalMove;
        this.totalUos = totalUos;
    }
}
