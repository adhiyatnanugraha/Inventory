package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.JobSheetDto;
import com.sayurbox.backend.dto.PoBySkuIdDto;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.request.SaveTargetMovementRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.InventoryService;
import com.sayurbox.backend.service.StockMovementService;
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
@RequestMapping(STOCKMOVEMENT_CONTROLLER_URL)
public class StockMovementController {
    private static final Logger LOGGER = LoggerFactory.getLogger(StockMovementController.class);

    @Autowired
    private StockMovementService stockMovementService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private SyncService syncService;

    @Operation(
            summary = "Stock movement save",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/save")
    public GenericResponse saveStockMovement(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);

            JobSheetDto staging = stockMovementService.saveStockMovement(jobPostRequest.getJobPost(), email);

            return new DataResponse(Utilities.isNotBlank(staging), staging);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Stock movement submit",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/submit")
    public GenericResponse submitStockMovement(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            var email = ThreadContext.get(USER_EMAIL);

            JobSheetDto jobPost = jobPostRequest.getJobPost();

            JobPostResponse submitStockMovement = stockMovementService.submitStockMovement(jobPostRequest, email);


            if (Boolean.TRUE.equals(submitStockMovement.getIsSuccess())) {
                List<String> skuIds = stockMovementService.getListSkuUuid(jobPost);
                Runnable syncRunnable = new SyncSkusRunnable(syncService, jobPost.getWarehouseSource(), skuIds, email, CODE_TRANSACTION_STOCK_MOVEMENT);
                Thread syncThread = new Thread(syncRunnable);
                syncThread.start();
            }


            return new DataResponse(submitStockMovement.getIsSuccess(), submitStockMovement.getJobPost(), submitStockMovement.getMessage(), submitStockMovement.getIsSubmitted());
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
    public GenericResponse getPoBySkuid(@RequestParam(name = "warehouseUuid") String warehouseUuid,
                                        @RequestParam(name = "areaId") Long areaId,
                                        @RequestParam(name = "skuId") String skuId, HttpServletResponse response) {
        try {
            PoBySkuIdDto poBySkuId = stockMovementService.getPoBySkuId(warehouseUuid, areaId, skuId);
            return new DataResponse(true, poBySkuId);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get Stock Movement PO's by WMS PO SKU Code",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse Uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "areaId", description = "Area Id", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "wmsPoSkuCode", description = "WMS PO SKU Code", in = ParameterIn.QUERY, required = true)
            }
    )
    @GetMapping(value = {"/poByPoSkuCode"})
    @ResponseBody
    public GenericResponse getStockTakePoByPoSkuCode(@RequestParam(name = "warehouseUuid") String warehouseUuid,
                                                     @RequestParam(name = "areaId") Long areaId,
                                                     @RequestParam(name = "wmsPoSkuCode") String wmsPoSkuCode,
                                                     HttpServletResponse response) {
        try {
            var poBySkuId = stockMovementService.getPoByPoSkuCode(warehouseUuid, areaId, wmsPoSkuCode);
            return new DataResponse(true, poBySkuId);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @GetMapping(value = {"/unfinishedEntries"})
    public GenericResponse getUnfinishedEntries(HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);
            return new DataResponse(true, stockMovementService.getUnfinishedEntries(email));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


    @Operation(
            summary = "Discard an Stock movement job",
            description = "Discard an unfinished entry or saved Stock movement job",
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
            InvStagingJob job = inventoryService.getJob(jobId, CODE_TRANSACTION_STOCK_MOVEMENT);
            if (job == null) {
                return new GenericResponse(false, String.format(MESSAGE_STOCK_MOVEMENT_JOB_NOT_FOUND, jobId));
            }

            if (job.getStatus() == 1) {
                return new GenericResponse(false, String.format(MESSAGE_STOCK_MOVEMENT_JOB_ALREADY_SUBMITTED, jobId));
            }

            List<InvStaging> stagings = inventoryService.getStagingsByJob(job);
            if (Utilities.isNotBlank(stagings)) {
                inventoryService.deleteStagings(stagings);
            }

            inventoryService.deleteJob(job);

            return new GenericResponse(true, String.format(MESSAGE_STOCK_MOVEMENT_JOB_SUCCESSFULLY_DISCARDED, jobId));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Stock movement reload quantity",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/reload_quantity")
    public GenericResponse reloadQuantityStockMovement(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            JobSheetDto jobPost = jobPostRequest.getJobPost();
            var jobPostResponse = stockMovementService.reloadQuantity(jobPost);

            return new DataResponse(jobPostResponse.getIsSuccess(), jobPostResponse.getJobPost());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Save multiple target movements",
            description = "Save multiple target movements endpoint",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = {
                    @Content(schema = @Schema(implementation = SaveTargetMovementRequest.class))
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
    @PostMapping(value = "/target_movements/save")
    public GenericResponse saveTargetMovements(@RequestBody SaveTargetMovementRequest request, HttpServletResponse response) {
        LOGGER.info("SaveTargetMovementRequest size : {}", request.getData().size());
        try {
            stockMovementService.saveTargetMovements(request.getData());
            return new GenericResponse(true, String.format(MESSAGE_TARGET_MOVEMENTS_SAVED, request.getData().size()));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }
}
