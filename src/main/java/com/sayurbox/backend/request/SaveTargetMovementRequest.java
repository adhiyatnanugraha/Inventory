package com.sayurbox.backend.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sayurbox.backend.dto.TargetMovementDto;
import lombok.Data;

import java.util.List;

/**
 * User: gardiary
 * Date: 09/08/21, 11.58
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SaveTargetMovementRequest {
    private List<TargetMovementDto> data;
}
