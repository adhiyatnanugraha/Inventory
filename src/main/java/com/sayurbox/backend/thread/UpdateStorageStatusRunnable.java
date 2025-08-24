package com.sayurbox.backend.thread;

import java.util.List;

public class UpdateStorageStatusRunnable implements Runnable{


    private List<Long> containerIdList;
    private List<Long> palletIdList;
    private List<Long> shelfIdList;
    private String storageStatus;
    private String warehouseUuid;

    public UpdateStorageStatusRunnable(List<Long> containerIdList,
                                       List<Long> palletIdList,
                                       List<Long> shelfIdList,
                                       String storageStatus) {
        this.containerIdList = containerIdList;
        this.palletIdList = palletIdList;
        this.shelfIdList = shelfIdList;
        this.storageStatus = storageStatus;
    }


    @Override
    public void run() {

    }
}
