package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.request.PoSkuInfoIdRequest;
import com.sayurbox.backend.request.SaveTargetRepackRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.InventoryService;
import com.sayurbox.backend.service.RepackService;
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
@RequestMapping(REPACK_CONTROLLER_URL)
public class RepackController {
    private static final Logger LOGGER = LoggerFactory.getLogger(RepackController.class);

    @Autowired
    private RepackService repackService;
    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private SyncService syncService;


    @Operation(
            summary = "Repack Unfinished Entries",
            description = "Display Repack Unfinished Entries for logged user",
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
            String email = ThreadContext.get(USER_EMAIL);
            return new DataResponse(true, repackService.getUnfinishedEntries(email));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Save a Repack",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/save")
    public GenericResponse saveRepack(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            String email = ThreadContext.get(USER_EMAIL);

            JobSheetDto staging = repackService.saveRepack(jobPostRequest.getJobPost(), email);
            return new DataResponse(Utilities.isNotBlank(staging), staging);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }

    }

    @Operation(
            summary = "Submit a Repack",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/submit")
    public GenericResponse submitRepack(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
//
        try {
            String email = ThreadContext.get(USER_EMAIL);

            JobSheetDto jobPost = jobPostRequest.getJobPost();

            JobPostResponse jobResponse = repackService.submitRepack(jobPostRequest, email);

            if (Boolean.TRUE.equals(jobResponse.getIsSuccess())) {
                List<String> skuIds = repackService.getListSkuUuid(jobPost);
                Runnable syncRunnable = new SyncSkusRunnable(syncService, jobPost.getWarehouseSource(), skuIds, email, CODE_TRANSACTION_REPACK);
                Thread syncThread = new Thread(syncRunnable);
                syncThread.start();
            }

            return new DataResponse(jobResponse.getIsSuccess(), jobResponse.getJobPost(), jobResponse.getMessage(), jobResponse.getIsSubmitted());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get PO by SKU Id Repack",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse Uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "skuId", description = "SKU Id", in = ParameterIn.QUERY, required = true)
            }
    )
    @GetMapping(value = {"/poBySkuId"})
    @ResponseBody
    public GenericResponse getPoBySkuIdRepack(@RequestParam(name = "warehouseUuid") String warehouseUuid, @RequestParam(name = "skuId") String skuId, HttpServletResponse response) {
        try {
            PoBySkuIdDto poBySkuId = repackService.getPoBySkuId(warehouseUuid, skuId);
            return new DataResponse(true, poBySkuId);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get Repack PO's by WMS PO SKU Code",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse Uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "wmsPoSkuCode", description = "WMS PO SKU Code", in = ParameterIn.QUERY, required = true)
            }
    )
    @GetMapping(value = {"/poByPoSkuCode"})
    @ResponseBody
    public GenericResponse getPoByPoSkuCodeRepack(@RequestParam(name = "warehouseUuid") String warehouseUuid, @RequestParam(name = "wmsPoSkuCode") String wmsPoSkuCode, HttpServletResponse response) {
        try {
            List<PoItem> poBySkuId = repackService.getPoByPoSkuCode(warehouseUuid, wmsPoSkuCode);
            return new DataResponse(true, poBySkuId);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Discard an Repack job",
            description = "Discard an unfinished entry or saved Repack job",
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
            InvStagingJob job = inventoryService.getJob(jobId, CODE_TRANSACTION_REPACK);
            if (job == null) {
                return new GenericResponse(false, String.format(MESSAGE_REPACK_JOB_NOT_FOUND, jobId));
            }

            if (job.getStatus() == 1) {
                return new GenericResponse(false, String.format(MESSAGE_REPACK_JOB_ALREADY_SUBMITTED, jobId));
            }

            List<InvStaging> stagings = inventoryService.getStagingsByJob(job);
            if (Utilities.isNotBlank(stagings)) {
                inventoryService.deleteStagings(stagings);
            }

            inventoryService.deleteJob(job);

            return new GenericResponse(true, String.format(MESSAGE_REPACK_JOB_SUCCESSFULLY_DISCARDED, jobId));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Row validation when upload",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = {"/rowValidationUpload"})
    @ResponseBody
    public GenericResponse rowValidationUpload(@RequestBody PoSkuInfoIdRequest poSkuInfoIdRequest, HttpServletResponse response) {
        try {

            List<RowValidInvSummariesDto> listResponse = repackService.rowValidationInvSummaries(poSkuInfoIdRequest.getData());
            return new DataResponse(true, listResponse);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get Total Weight per SKU for Repack",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "skuId", description = "SKU ID", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "uom", description = "UOM", in = ParameterIn.QUERY, required = true)
            }
    )
    @GetMapping(value = {"/totalWeightBySku"})
    @ResponseBody
    public GenericResponse getTotalWeightBySku(@RequestParam(name = "warehouseUuid") String warehouseUuid, @RequestParam(name = "skuId") String skuId,
                                               @RequestParam(name = "uom") String uom, HttpServletResponse response) {
        try {
            var totalWeightBySkuDto = repackService.getTotalWeightBySkuRepack(warehouseUuid, skuId, uom);
            return new DataResponse(true, totalWeightBySkuDto);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Save multiple target repacks",
            description = "Save multiple target repacks endpoint",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = {
                    @Content(schema = @Schema(implementation = SaveTargetRepackRequest.class))
            }, required = true),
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
    @PostMapping(value = "/target_repacks/save")
    public GenericResponse saveTargetRepacks(@RequestBody SaveTargetRepackRequest request, HttpServletResponse response) {
        LOGGER.info("SaveTargetRepackRequest size : {}", request.getData().size());
        try {
            repackService.saveTargetRepacks(request.getData());
            return new GenericResponse(true, String.format(MESSAGE_TARGET_REPACKS_SAVED, request.getData().size()));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Repack reload quantity",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/reload_quantity")
    public GenericResponse reloadQuantityRepack(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            JobSheetDto jobPost = jobPostRequest.getJobPost();
            var jobPostResponse = repackService.reloadQuantity(jobPost);

            return new DataResponse(jobPostResponse.getIsSuccess(), jobPostResponse.getJobPost());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


}
