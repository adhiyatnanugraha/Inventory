package com.sayurbox.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties
public class PropertyConfig {
    @Value("${inventory.stock.take.reset.hour}")
    private Integer stockTakeResetHour;

    @Value("${inventory.stock.transfer.reset.hour}")
    private Integer stockTransferResetHour;

    @Value("${inventory.stock.movement.cut.off.hour}")
    private Integer stockMovementCutOffHour;

    @Value("${inventory.stock.movement.reset.hour}")
    private Integer stockMovementResetHour;

    @Value("${inventory.repack.cut.off.hour}")
    private Integer repackCutOffHour;

    @Value("${inventory.repack.reset.hour}")
    private Integer repackResetHour;

    @Value("${inventory.waste.reset.hour}")
    private Integer wasteResetHour;

    @Value("${inventory.additional.outbound.reset.hour}")
    private Integer additionalOutboundResetHour;

    @Value("${inventory.additional.inbound.reset.hour}")
    private Integer additionalInboundResetHour;

    @Value("${inventory.s3.bucket.name}")
    private String bucketNameKey;

    public Integer getStockTakeResetHour() {
        return stockTakeResetHour;
    }

    public Integer getStockTransferResetHour() {
        return stockTransferResetHour;
    }

    public Integer getStockMovementCutOffHour() {
        return stockMovementCutOffHour;
    }

    public Integer getStockMovementResetHour() {
        return stockMovementResetHour;
    }

    public Integer getRepackCutOffHour() {
        return repackCutOffHour;
    }

    public Integer getRepackResetHour() {
        return repackResetHour;
    }

    public Integer getWasteResetHour() {
        return wasteResetHour;
    }

    public Integer getAdditionalOutboundResetHour() {
        return additionalOutboundResetHour;
    }

    public Integer getAdditionalInboundResetHour() {
        return additionalInboundResetHour;
    }

    public String getS3BucketNameKey() {
        return bucketNameKey;
    }


}
