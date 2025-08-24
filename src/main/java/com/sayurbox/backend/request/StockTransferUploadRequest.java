package com.sayurbox.backend.request;

import com.sayurbox.backend.dto.StockTransferItem;
import lombok.Data;

import java.util.List;

@Data
public class StockTransferUploadRequest {
    private List<StockTransferItem> data;
}
