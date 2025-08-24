package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.JobSheetDto;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.AdditionalOutboundService;
import com.sayurbox.backend.service.InventoryService;
import com.sayurbox.backend.service.SyncService;
import com.sayurbox.backend.thread.SyncSkusRunnable;
import com.sayurbox.backend.util.Utilities;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.apache.logging.log4j.ThreadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

import static com.sayurbox.backend.util.Constants.*;

@RestController
@RequestMapping(OUTBOUND_CONTROLLER_URL)
public class AdditionalOutboundController {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdditionalOutboundController.class);

    @Autowired
    private AdditionalOutboundService outboundService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private SyncService syncService;

    @Operation(
            summary = "Outbound Unfinished Entries",
            description = "Display Outbound Unfinished Entries for logged user",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response",
                            content = {
                                    @Content(schema = @Schema(implementation = DataResponse.class))
                            }
                    )
            }
    )
    @GetMapping(value = "/unfinishedEntries")
    public GenericResponse getUnfinishedEntries(HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);
            return new DataResponse(true, outboundService.getUnfinishedEntries(email));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Save an Outbound",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/save")
    public GenericResponse saveOutbound(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            String email = ThreadContext.get(USER_EMAIL);

            JobSheetDto staging = outboundService.saveOutbound(jobPostRequest.getJobPost(), email);
            return new DataResponse(Utilities.isNotBlank(staging), staging);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Submit an Outbound",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/submit")
    public GenericResponse submitOutbound(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            var email = ThreadContext.get(USER_EMAIL);
            JobSheetDto jobPost = jobPostRequest.getJobPost();

            JobPostResponse jobResponse = outboundService.submitOutbound(jobPostRequest, email);


            if (Boolean.TRUE.equals(jobResponse.getIsSuccess())) {
                // sync sku after submit
                List<String> skuIds = outboundService.getListSkuUuid(jobPost);
                Runnable syncRunnable = new SyncSkusRunnable(syncService, jobPost.getWarehouseSource(), skuIds, email, CODE_TRANSACTION_OUTBOUND);
                Thread syncThread = new Thread(syncRunnable);
                syncThread.start();
            }

            return new DataResponse(jobResponse.getIsSuccess(), jobResponse.getJobPost(), jobResponse.getMessage(), jobResponse.getIsSubmitted());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


    @Operation(
            summary = "Get PO by SKU Id",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/poBySkuId"})
    @ResponseBody
    public GenericResponse getPoBySkuId(@RequestParam(name = "warehouseUuid") String warehouseUuid,
                                        @RequestParam(name = "areaId") Long areaId,
                                        @RequestParam(name = "skuId") String skuId,
                                        HttpServletResponse response) {
        try {
            var poBySkuId = outboundService.getPoBySkuId(warehouseUuid, areaId, skuId);
            return new DataResponse(true, poBySkuId);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Discard an Outbound job",
            description = "Discard an unfinished entry or saved Outbound job",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "jobId", description = "Staging Job ID", in = ParameterIn.QUERY, required = true)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response",
                            content = {
                                    @Content(schema = @Schema(implementation = GenericResponse.class))
                            }
                    )
            }
    )
    @GetMapping(value = "/discard")
    public GenericResponse discard(@RequestParam Long jobId, HttpServletResponse response) {
        try {
            InvStagingJob job = inventoryService.getJob(jobId, CODE_TRANSACTION_OUTBOUND);
            if (job == null) {
                return new GenericResponse(false, String.format(MESSAGE_OUTBOUND_JOB_NOT_FOUND, jobId));
            }

            if (job.getStatus() == 1) {
                return new GenericResponse(false, String.format(MESSAGE_OUTBOUND_JOB_ALREADY_SUBMITTED, jobId));
            }

            List<InvStaging> stagings = inventoryService.getStagingsByJob(job);
            if (Utilities.isNotBlank(stagings)) {
                inventoryService.deleteStagings(stagings);
            }

            inventoryService.deleteJob(job);

            return new GenericResponse(true, String.format(MESSAGE_OUTBOUND_JOB_SUCCESSFULLY_DISCARDED, jobId));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Outbound reload quantity",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/reload_quantity")
    public GenericResponse reloadQuantityOutbound(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            JobSheetDto jobPost = jobPostRequest.getJobPost();
            var jobPostResponse = outboundService.reloadQuantity(jobPost);

            return new DataResponse(jobPostResponse.getIsSuccess(), jobPostResponse.getJobPost());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }
}
