package com.sayurbox.backend.service;

import com.sayurbox.backend.dto.AssetDashboardDto;
import com.sayurbox.backend.persistence.dao.InvStorageContainerDao;
import com.sayurbox.backend.persistence.dao.InvStoragePalletDao;
import com.sayurbox.backend.persistence.dao.InvStorageShelfDao;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
public class AssetService extends BaseService{

    @Autowired
    private InvStorageContainerDao invStorageContainerDao;

    @Autowired
    private InvStoragePalletDao invStoragePalletDao;

    @Autowired
    private InvStorageShelfDao invStorageShelfDao;

    public AssetDashboardDto getTotalAssetCount(String warehouseUuid) {
        if(Utilities.isBlank(warehouseUuid))
            return null;

        var totalCountContainer = invStorageContainerDao.countByWarehouseUuidAndContainerCodeContainingAndActiveTrue(
                warehouseUuid, "");

        var totalCountPallet = invStoragePalletDao.countByWarehouseUuidAndPalletCodeContainingAndActiveTrue(
                warehouseUuid, "");

        var totalCountShelf = invStorageShelfDao.countByWarehouseUuidAndShelfCodeContainingAndActiveTrue(
                warehouseUuid, "");

        var totalAssetCount = totalCountContainer + totalCountPallet + totalCountShelf;

        var assetDashboard = new AssetDashboardDto();
        assetDashboard.setTotalCount(totalAssetCount);
        return assetDashboard;

    }


    public AssetDashboardDto getFreeAssetCount(String warehouseUuid) {
        if(Utilities.isBlank(warehouseUuid))
            return null;

        var freeCountContainer = invStorageContainerDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_FREE);

        var freeCountPallet = invStoragePalletDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_FREE);

        var freeCountShelf = invStorageShelfDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_FREE);

        var freeAssetCount = freeCountContainer + freeCountShelf + freeCountPallet;

        var assetDashboard = new AssetDashboardDto();
        assetDashboard.setFreeCount(freeAssetCount);
        return assetDashboard;

    }

    public AssetDashboardDto getUsedAssetCount(String warehouseUuid) {
        if(Utilities.isBlank(warehouseUuid))
            return null;

        var usedCountContainer = invStorageContainerDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_USED);

        var usedCountPallet = invStoragePalletDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_USED);

        var usedCountShelf = invStorageShelfDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_USED);

        var usedAssetCount = usedCountContainer + usedCountPallet + usedCountShelf;

        var assetDashboard = new AssetDashboardDto();
        assetDashboard.setUsedCount(usedAssetCount);
        return assetDashboard;

    }

    public AssetDashboardDto getGoodAssetCount(String warehouseUuid) {
        if(Utilities.isBlank(warehouseUuid))
            return null;

        var goodCountContainer = invStorageContainerDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(warehouseUuid,
                Constants.STORAGE_CONDITION_GOOD);

        var goodCountPallet = invStoragePalletDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(warehouseUuid,
                Constants.STORAGE_CONDITION_GOOD);

        var goodCountShelf = invStorageShelfDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(warehouseUuid,
                Constants.STORAGE_CONDITION_GOOD);

        var goodAssetCount = goodCountContainer + goodCountPallet + goodCountShelf;

        var assetDashboard = new AssetDashboardDto();
        assetDashboard.setGoodCount(goodAssetCount);
        return assetDashboard;

    }

    public AssetDashboardDto getBadAssetCount(String warehouseUuid) {
        if(Utilities.isBlank(warehouseUuid))
            return null;

        var badCountContainer = invStorageContainerDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(warehouseUuid,
                Constants.STORAGE_CONDITION_BAD);

        var badCountPallet = invStoragePalletDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(warehouseUuid,
                Constants.STORAGE_CONDITION_BAD);

        var badCountShelf = invStorageShelfDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(warehouseUuid,
                Constants.STORAGE_CONDITION_BAD);

        var badAssetCount = badCountContainer + badCountPallet + badCountShelf;

        var assetDashboard = new AssetDashboardDto();
        assetDashboard.setBadCount(badAssetCount);
        return assetDashboard;

    }

    public AssetDashboardDto getAssetsDashboard(String warehouseUuid){
        if(Utilities.isBlank(warehouseUuid))
            return null;

        BlockingQueue<AssetDashboardDto> blockingQueue = new LinkedBlockingQueue<>(3);
        var containerProducer = new AssetQueueProducer("container", blockingQueue, this, warehouseUuid);
        var palletProducer= new AssetQueueProducer("pallet", blockingQueue, this, warehouseUuid);
        var shelfProducer = new AssetQueueProducer("shelf", blockingQueue, this, warehouseUuid);

        new Thread(containerProducer).start();
        new Thread(palletProducer).start();
        new Thread(shelfProducer).start();
        int counter = 0;

        List<AssetDashboardDto> assetDashboardDtoList = new ArrayList<>();

        while (true) {
            try {
                AssetDashboardDto item = blockingQueue.take();
                assetDashboardDtoList.add(item);
                counter++;
            } catch (InterruptedException exception){
                System.out.println("Consume failed");
            }
            if (counter >= 3) {
                break;
            }
        }
        var allTypeAssetDashboard = new AssetDashboardDto(0L,0L,0L,0L,0L);
        for(AssetDashboardDto assetDashboardDto: assetDashboardDtoList) {
            System.out.println(assetDashboardDto.getTotalCount());
        }


        return allTypeAssetDashboard;

    }

    public AssetDashboardDto getContainerDashboard(String warehouseUuid){
        var totalCount = invStorageContainerDao.countByWarehouseUuidAndContainerCodeContainingAndActiveTrue(
                warehouseUuid, "");

        var freeCount = invStorageContainerDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_FREE);

        var usedCount = invStorageContainerDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_USED);

        var goodCount = invStorageContainerDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(
                warehouseUuid, Constants.STORAGE_CONDITION_GOOD);

        var badCount = invStorageContainerDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(warehouseUuid,
                Constants.STORAGE_CONDITION_BAD);

        return new AssetDashboardDto(totalCount, freeCount, usedCount, goodCount, badCount);
    }

    public AssetDashboardDto getPalletDashboard(String warehouseUuid){
        var totalCount = invStoragePalletDao.countByWarehouseUuidAndPalletCodeContainingAndActiveTrue(
                warehouseUuid, "");

        var freeCount = invStoragePalletDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_FREE);

        var usedCount = invStoragePalletDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_USED);

        var goodCount = invStoragePalletDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(
                warehouseUuid, Constants.STORAGE_CONDITION_GOOD);

        var badCount = invStoragePalletDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(warehouseUuid,
                Constants.STORAGE_CONDITION_BAD);

        return new AssetDashboardDto(totalCount, freeCount, usedCount, goodCount, badCount);
    }

    public AssetDashboardDto getShelfDashboard(String warehouseUuid){
        var totalCount = invStorageShelfDao.countByWarehouseUuidAndShelfCodeContainingAndActiveTrue(
                warehouseUuid, "");

        var freeCount = invStorageShelfDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_FREE);

        var usedCount = invStorageShelfDao.countByWarehouseUuidAndUsageStatusAndActiveTrue(warehouseUuid,
                Constants.STORAGE_USAGE_STATUS_USED);

        var goodCount = invStorageShelfDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(
                warehouseUuid, Constants.STORAGE_CONDITION_GOOD);

        var badCount = invStorageShelfDao.countByWarehouseUuidAAndStorageConditionAndActiveTrue(warehouseUuid,
                Constants.STORAGE_CONDITION_BAD);

        return new AssetDashboardDto(totalCount, freeCount, usedCount, goodCount, badCount);
    }




    private class  AssetQueueProducer implements Runnable{
        private String assetType;
        private BlockingQueue<AssetDashboardDto> blockingQueue;
        private AssetService assetService;
        private String warehouseUuid;

        AssetQueueProducer(String assetType, BlockingQueue<AssetDashboardDto> blockingQueue,
                AssetService assetService, String warehouseUuid){
            this.assetType = assetType;
            this.blockingQueue = blockingQueue;
            this.assetService= assetService;
            this.warehouseUuid = warehouseUuid;
        }

        @Override
        public void run() {
            try {
                var assetDashboard = new AssetDashboardDto();
                if (assetType.equalsIgnoreCase("container")){
                    assetDashboard = assetService.getContainerDashboard(warehouseUuid);
                }
                if (assetType.equalsIgnoreCase("pallet")) {
                    assetDashboard = assetService.getPalletDashboard(warehouseUuid);
                }
                if (assetType.equalsIgnoreCase("shelf")) {
                    assetDashboard = assetService.getShelfDashboard(warehouseUuid);
                }

                this.blockingQueue.put(assetDashboard);
            } catch (InterruptedException exception) {
                exception.printStackTrace();
            }

        }
    }

}


