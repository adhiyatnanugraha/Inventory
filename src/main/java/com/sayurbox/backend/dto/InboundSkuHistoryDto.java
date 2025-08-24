package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sayurbox.backend.persistence.domain.InvInventoryHistory;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InboundSkuHistoryDto implements Serializable {
    private Boolean isSuccess = true;
    private List<InvInventoryHistory> listHistory;
    private List<InboundSkuDto> list;
}
