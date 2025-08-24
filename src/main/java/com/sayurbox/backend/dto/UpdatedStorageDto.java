package com.sayurbox.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatedStorageDto {
    private List<Long> containerIdList;
    private List<Long> palleIdList;
    private List<Long> shelfIdList;
}
