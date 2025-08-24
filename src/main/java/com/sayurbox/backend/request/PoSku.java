package com.sayurbox.backend.request;

import lombok.Data;

import java.util.List;

@Data
public class PoSku {

    private String skuUuid;
    private List<SkuWeight> poList;

}
