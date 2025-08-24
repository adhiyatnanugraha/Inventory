package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper=false)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class InvUserDto implements Serializable {
    private static final Long serialVersionUID = 3182587295771987591L;

    private String email;
    private String role;
    private List<DropdownValueDto> modules;
    private List<DropdownValueDto> categories;
    private WarehousesDto warehouse;
    private Boolean isActive;
    private Date createdAt;

}
