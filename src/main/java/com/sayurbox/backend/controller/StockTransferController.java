package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.JobSheetDto;
import com.sayurbox.backend.dto.PoBySkuIdDto;
import com.sayurbox.backend.dto.RowValidInvSummariesDto;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.request.StockTransferUploadRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.InventoryService;
import com.sayurbox.backend.service.StockTransferService;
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
import java.util.ArrayList;
import java.util.List;

import static com.sayurbox.backend.util.Constants.*;

@RestController
@RequestMapping(STOCKTTRANSFER_CONTROLLER_URL)
public class StockTransferController {
    private static final Logger LOGGER = LoggerFactory.getLogger(StockTransferController.class);

    @Autowired
    private StockTransferService stockTransferService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private SyncService syncService;

    @Operation(
            summary = "Stock Transfer Unfinished Entries",
            description = "Display Stock Transfer Unfinished Entries for logged user",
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
            return new DataResponse(true, stockTransferService.getUnfinishedEntries(email));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Save a Stock Transfer",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/save")
    public GenericResponse saveStockTransfer(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);

            JobSheetDto staging = stockTransferService.saveStockTransfer(jobPostRequest.getJobPost(), email);
            return new DataResponse(Utilities.isNotBlank(staging), staging);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Submit a Stock Transfer",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/submit")
    public GenericResponse submitStockTransfer(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);
            JobSheetDto jobPost = jobPostRequest.getJobPost();

            JobPostResponse jobResponse = stockTransferService.submitStockTransfer(jobPostRequest, email);

            if (Boolean.FALSE.equals(jobResponse.getIsSuccess())) {
                if (!Utilities.isNotBlank(jobPostRequest.getSource()) || !jobPostRequest.getSource().equals(UPLOAD_TEXT)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                }
            } else {
                List<String> skuIds = stockTransferService.getListSkuUuid(jobPost);
                Runnable syncRunnable = new SyncSkusRunnable(syncService, jobPost.getWarehouseSource(), skuIds, email, CODE_TRANSACTION_STOCK_TRANSFER);
                Thread syncThread = new Thread(syncRunnable);
                syncThread.start();
            }
            if (Utilities.isNotBlank(jobPostRequest.getSource()) && jobPostRequest.getSource().equals(UPLOAD_TEXT)) {
                if (Utilities.isNotBlank(jobResponse.getData())) {
                    return new DataResponse(jobResponse.getIsSuccess(), jobResponse.getData(), jobResponse.getMessage(), jobResponse.getIsSubmitted());
                } else {
                    return new DataResponse(jobResponse.getIsSuccess(), jobResponse.getJobPost(), jobResponse.getMessage(), jobResponse.getIsSubmitted());
                }
            } else {
                return new DataResponse(jobResponse.getIsSuccess(), jobResponse.getJobPost(), jobResponse.getMessage(), jobResponse.getIsSubmitted());
            }
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get Stock Transfer PO by SKU Id",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse Uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "areaId", description = "Area Id", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "skuId", description = "SKU Id", in = ParameterIn.QUERY, required = true)
            }
    )
    @GetMapping(value = {"/poBySkuId"})
    @ResponseBody
    public GenericResponse getStockTransferPoBySkuId(@RequestParam(name = "warehouseUuid") String warehouseUuid,
                                                     @RequestParam(name = "areaId") Long areaId,
                                                     @RequestParam(name = "skuId") String skuId, HttpServletResponse response) {
        try {
            PoBySkuIdDto poBySkuId = stockTransferService.getPoBySkuId(warehouseUuid, areaId, skuId);
            return new DataResponse(true, poBySkuId);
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
    public GenericResponse rowValidationUpload(@RequestBody StockTransferUploadRequest stockTransferUploadRequest, HttpServletResponse response) {
        try {
            var stockTransferData = stockTransferUploadRequest.getData();
            List<RowValidInvSummariesDto> listResponse = new ArrayList<>();
            if (Utilities.isNotBlank(stockTransferData)) {
                listResponse = stockTransferService.rowValidationInvSummaries(stockTransferUploadRequest.getData());
            }
            if (listResponse.isEmpty()) {
                return new DataResponse(false, listResponse, "Sku Summaries is empty Or not active");
            } else {
                return new DataResponse(true, listResponse);
            }
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Discard a Stock Transfer job",
            description = "Discard an unfinished entry or saved Stock Transfer job",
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
            InvStagingJob job = inventoryService.getJob(jobId, CODE_TRANSACTION_STOCK_TRANSFER);
            if (job == null) {
                return new GenericResponse(false, String.format(MESSAGE_STOCK_TRANSFER_JOB_NOT_FOUND, jobId));
            }

            if (job.getStatus() == 1) {
                return new GenericResponse(false, String.format(MESSAGE_STOCK_TRANSFER_JOB_ALREADY_SUBMITTED, jobId));
            }

            List<InvStaging> stagings = inventoryService.getStagingsByJob(job);
            if (Utilities.isNotBlank(stagings)) {
                inventoryService.deleteStagings(stagings);
            }

            inventoryService.deleteJob(job);

            return new GenericResponse(true, String.format(MESSAGE_STOCK_TRANSFER_JOB_SUCCESSFULLY_DISCARDED, jobId));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Stock transfer reload quantity",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/reload_quantity")
    public GenericResponse reloadQuantityStockTransfer(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            JobSheetDto jobPost = jobPostRequest.getJobPost();
            var jobPostResponse = stockTransferService.reloadQuantity(jobPost);

            return new DataResponse(jobPostResponse.getIsSuccess(), jobPostResponse.getJobPost());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


}
