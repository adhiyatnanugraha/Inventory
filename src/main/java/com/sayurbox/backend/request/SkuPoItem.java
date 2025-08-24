package com.sayurbox.backend.request;

import lombok.Data;

import java.util.List;

@Data
public class SkuPoItem {
    private String skuSummaryId;
    private String skuSummaryName;
    private PoItemUom poItemUom;
    private List<SkuItem> basePo;

}
