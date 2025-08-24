package com.sayurbox.backend.thread;

import com.sayurbox.backend.service.SyncService;
import java.util.List;

public class SyncSkusRunnable implements Runnable {
    private final SyncService syncService;
    private final String warehouseUuid;
    private final List<String> skuIds;
    private final String email;
    private final String codeTransaction;

    public SyncSkusRunnable(SyncService syncService, String warehouseUuid, List<String> skuIds, String email, String codeTransaction) {
        this.syncService = syncService;
        this.warehouseUuid = warehouseUuid;
        this.skuIds = skuIds;
        this.email = email;
        this.codeTransaction = codeTransaction;
    }

    @Override
    public void run() {
        syncService.syncSkus(warehouseUuid, skuIds, email, codeTransaction);
    }
}
