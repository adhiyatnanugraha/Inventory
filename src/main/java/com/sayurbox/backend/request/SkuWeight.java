package com.sayurbox.backend.request;

import lombok.Data;
import java.util.List;

@Data
public class SkuWeight {
    private Long expiryDate;
    private Long inboundDate;
    private String supplierId;
    private String supplierName;
    private String wmsPoSkuCode;
    private List<SkuItemWeight> itemList;
}
