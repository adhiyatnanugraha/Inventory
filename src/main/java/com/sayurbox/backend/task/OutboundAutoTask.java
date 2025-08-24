package com.sayurbox.backend.task;

import com.sayurbox.backend.config.InvConfig;
import com.sayurbox.backend.persistence.dao.InvStagingJobDao;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.service.AdditionalOutboundService;
import com.sayurbox.backend.service.RedisService;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Configuration
public class OutboundAutoTask
{
    private static final Logger LOGGER = LoggerFactory.getLogger(OutboundAutoTask.class);

    @Autowired
    private AdditionalOutboundService outboundService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private InvStagingJobDao invStagingJobDao;

    @Autowired
    private InvConfig invConfig;

    @Scheduled(cron = "${outbound.cron}",zone="Asia/Jakarta")
    public void scheduleTaskWithCronExpression() {
        var nowTime = Utilities.getCurrentDateTime();
        LOGGER.info("outbound scheduller execute at :{}",nowTime);
        Date startTime = Utilities.getStartOfDay(nowTime);
        Date endTime = Utilities.getTodayAt(23); //endtime at 23

        Long remainingTime = endTime.getTime() - Utilities.getCurrentDateTime().getTime();

        String isEnable = invConfig.getConfigMap().get(Constants.SCHEDULER_ADD_OUTBOUND);
        Long isExecute = (Long)redisService.getValue(Constants.SCHEDULER_ADD_OUTBOUND);

        if(isEnable.equals("true") && Utilities.isBlank(isExecute)) {

            String warehouseUuid = invConfig.getConfigMap().get(Constants.SCHEDULER_WAREHOUSE_UUID);

            if (Utilities.isNotBlank(warehouseUuid)) {

                var createdBy = "system";
                String codeTransaction = Constants.CODE_TRANSACTION_OUTBOUND;

                List<InvStagingJob> jobList = invStagingJobDao.findAllByCreatedByAndCodeTransactionAndCreatedAtBetween(createdBy, codeTransaction, startTime, endTime);
                if (Boolean.TRUE.equals(jobList.isEmpty())) {
                    LOGGER.info("OutboundAutoTask running");
                    outboundService.autoSubmitOutbound(warehouseUuid);
                    redisService.setValue(Constants.SCHEDULER_ADD_OUTBOUND, Utilities.getCurrentDateTime().getTime(), remainingTime, TimeUnit.MILLISECONDS);
                } else {
                    LOGGER.info("Outbound job exist {}", jobList);
                }

            } else {
                LOGGER.info("Add outbound scheduler {}, and warehouse uuid:{}", isEnable, warehouseUuid);
            }
        }else{
            LOGGER.info("outbound scheduler isEnabled: {}, already running at {}", isEnable,isExecute);
        }
    }
}
