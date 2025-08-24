package com.sayurbox.backend.request;

import lombok.Data;

import java.util.List;

@Data
public class JobPost {

    private Long id;
    private String warehouseSource;
    private String warehouseDestination;
    private Long areaSource;
    private Long areaDestination;
    private List<PoSku> list;

}
