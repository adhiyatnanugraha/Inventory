package com.sayurbox.backend.request;

import com.sayurbox.backend.dto.LocationScanDto;
import lombok.Data;

import java.util.List;

@Data
public class ScanItem{
    private LocationScanDto shelf;
    private LocationScanDto pallet;
    private List<LocationScanDto> containerList;

}
