package com.sayurbox.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InboundSkuDto implements Serializable {
    private Boolean isSuccess = true;
    private String skuUuid;
    private String warehouseId;
    private String warehouseCode;
    private String skuNumber;
    private String skuDescription;
    private String category;
    private String unitOfMeassures;
    private String qty;
    private String photo;
    private String poSku;
    private Long expiryDate;
    private String expiryDateText;
    private Long inboundDate;
    private String errorMessage;
}
