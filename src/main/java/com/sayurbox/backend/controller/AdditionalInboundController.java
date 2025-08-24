package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.*;
import com.sayurbox.backend.persistence.domain.InvInventorySummaries;
import com.sayurbox.backend.persistence.domain.InvWarehouseArea;
import com.sayurbox.backend.request.*;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.AdditionalInboundService;
import com.sayurbox.backend.service.InventoryService;
import com.sayurbox.backend.service.SyncService;
import com.sayurbox.backend.service.WarehouseService;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;

import static com.sayurbox.backend.util.Constants.*;

@RestController
@RequestMapping(INBOUND_CONTROLLER_URL)
public class AdditionalInboundController {
    private static final Logger LOGGER = LoggerFactory.getLogger(AdditionalInboundController.class);

    @Autowired
    private AdditionalInboundService inboundService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private WarehouseService warehouseService;

    @Autowired
    private SyncService syncService;

    @Operation(
            summary = "Inbound Unfinished Entries",
            description = "Display Inbound Unfinished Entries for logged user",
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
            return new DataResponse(true, inboundService.getUnfinishedEntries(email));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Save an Inbound",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/save")
    public GenericResponse saveInbound(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);
            JobSheetDto staging = inboundService.saveInbound(jobPostRequest.getJobPost(), email);
            return new DataResponse(Utilities.isNotBlank(staging), staging);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Submit an Inbound",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/submit")
    public GenericResponse submitInbound(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);
            JobSheetDto jobPost = jobPostRequest.getJobPost();

            List<InvInventorySummaries> listStaging = inboundService.submitInbound(jobPostRequest.getJobPost(), email);

            if (Boolean.FALSE.equals(listStaging.isEmpty())) {
                // sync sku after submit
                List<String> skuIds = inboundService.getListSkuUuid(jobPost);
                Runnable syncRunnable = new SyncSkusRunnable(syncService, jobPost.getWarehouseSource(), skuIds, email, CODE_TRANSACTION_INBOUND);
                Thread syncThread = new Thread(syncRunnable);
                syncThread.start();
            }

            return new DataResponse(true, listStaging);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Submit an Inbound From Csv File",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/submitCsv")
    public GenericResponse submitInboundCsv(@RequestBody InboundJobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            LOGGER.info("Job post Request : {}", jobPostRequest);
            var email = ThreadContext.get(USER_EMAIL);

            if (Boolean.FALSE.equals(inboundService.validateJobRequest(jobPostRequest).getIsSuccess())) {
                LOGGER.info("is job request valid : {}", jobPostRequest.getIsSuccess());
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return new GenericResponse(false, HttpStatus.BAD_REQUEST.name());
            }

            InboundJobSheetDto inboundJobSheetDto = inboundService.submitInboundCsv(jobPostRequest, email);

            return new DataResponse(inboundJobSheetDto.getIsSuccess(), inboundJobSheetDto.getList());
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
                                        @RequestParam(name = "skuId") String skuId, HttpServletResponse response) {
        try {
            var poBySkuId = inboundService.getPoBySkuIdInbound(warehouseUuid, skuId);
            return new DataResponse(true, poBySkuId);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Discard an Inbound job",
            description = "Discard an unfinished entry or saved Inbound job",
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
            var job = inventoryService.getJob(jobId, CODE_TRANSACTION_INBOUND);
            if (job == null) {
                return new GenericResponse(false, String.format(MESSAGE_INBOUND_JOB_NOT_FOUND, jobId));
            }

            if (job.getStatus() == 1) {
                return new GenericResponse(false, String.format(MESSAGE_INBOUND_JOB_ALREADY_SUBMITTED, jobId));
            }

            var stagings = inventoryService.getStagingsByJob(job);
            if (Utilities.isNotBlank(stagings)) {
                inventoryService.deleteStagings(stagings);
            }

            inventoryService.deleteJob(job);

            return new GenericResponse(true, String.format(MESSAGE_INBOUND_JOB_SUCCESSFULLY_DISCARDED, jobId));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Create PO",
            description = "CreatePO / Save or update an Inventory Summaries",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(content = {
                    @Content(schema = @Schema(implementation = InventorySummaryRequest.class))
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
    @PostMapping(value = "/createPO")
    public GenericResponse saveInventorySummaries(@RequestBody InventorySummaryRequest invSummaryRequest, HttpServletResponse response) {
        try {
            InvWarehouseArea areaDestination;
            if (invSummaryRequest.getCodeTransaction().equalsIgnoreCase(CODE_TRANSACTION_INBOUND)) {
                if (Utilities.isBlank(invSummaryRequest.getAreaDestination())) {
                    return new GenericResponse(false, MESSAGE_AREA_DESTINATION_REQUIRED);
                }
                areaDestination = warehouseService.getWarehouseArea(invSummaryRequest.getAreaDestination());
                if (areaDestination == null) {
                    return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, invSummaryRequest.getAreaDestination()));
                }

                if (Utilities.isNotBlank(invSummaryRequest.getAreaSource())) {
                    InvWarehouseArea areaSource = warehouseService.getWarehouseArea(invSummaryRequest.getAreaSource());
                    if (areaSource == null) {
                        return new GenericResponse(false, String.format(MESSAGE_AREA_NOT_FOUND, invSummaryRequest.getAreaSource()));
                    }
                }

            } else {
                return new GenericResponse(false, String.format(MESSAGE_CODE_TRANSACTION_NOT_SUPPORTED, invSummaryRequest.getCodeTransaction()));
            }

            var ripenessLevel = invSummaryRequest.getRipenessLevel() != null && invSummaryRequest.getRipenessLevel() >= 0
                    ? invSummaryRequest.getRipenessLevel() : 0;
            var codeGrade = invSummaryRequest.getSkuUuid();
            var expiryDate = Utilities.isNotBlank(invSummaryRequest.getExpiryDate()) ?
                    Utilities.getStartOfDay(new Date(invSummaryRequest.getExpiryDate())) : null;

            invSummaryRequest.setPoSkuCode(inventoryService.getWmsPoSkuCodeIncremental());

            // prepare inv history
            var historyDto = new InvInventoryHistoryDto();
            historyDto.setAreaDestination(invSummaryRequest.getAreaDestination());
            historyDto.setAreaSource(invSummaryRequest.getAreaSource());
            historyDto.setCodeGrade(codeGrade);
            historyDto.setCodeTransaction(invSummaryRequest.getCodeTransaction());
            historyDto.setExpiryDate(expiryDate);
            historyDto.setInboundDate(new Date(invSummaryRequest.getInboundDate()));
            historyDto.setPhotos(invSummaryRequest.getPhoto());
            historyDto.setWmsPoSkuCode(invSummaryRequest.getPoSkuCode());
            historyDto.setQty(invSummaryRequest.getQty());
            historyDto.setRipenessLevel(ripenessLevel);
            historyDto.setSkuUuid(invSummaryRequest.getSkuUuid());
            historyDto.setSupplierName(invSummaryRequest.getSupplierName());
            historyDto.setSupplierUuid(invSummaryRequest.getSupplierUuid());
            historyDto.setUom(invSummaryRequest.getUom());
            historyDto.setWarehouseDestination(invSummaryRequest.getWarehouseDestination());
            historyDto.setWarehouseSource(invSummaryRequest.getWarehouseSource());

            // prepare inv summaries
            var summariesDto = new InvInventorySummariesDto();
            summariesDto.setArea(invSummaryRequest.getAreaDestination());
            summariesDto.setWarehouse(invSummaryRequest.getWarehouseDestination());

            summariesDto.setCodeGrade(codeGrade);
            summariesDto.setExpiryDate(expiryDate);
            summariesDto.setInboundDate(new Date(invSummaryRequest.getInboundDate()));
            summariesDto.setQty(invSummaryRequest.getQty());
            summariesDto.setPhotos(invSummaryRequest.getPhoto());
            summariesDto.setSkuUuid(invSummaryRequest.getSkuUuid());
            summariesDto.setSupplierUuid(invSummaryRequest.getSupplierUuid());
            summariesDto.setSupplierName(invSummaryRequest.getSupplierName());
            summariesDto.setUom(invSummaryRequest.getUom());
            summariesDto.setWmsPoSkuCode(invSummaryRequest.getPoSkuCode());

            inventoryService.saveInventoryHistoryAndSummaries(historyDto, summariesDto, areaDestination);

            return new GenericResponse(true, MESSAGE_INBOUND_CREATE_PO_SUCCESSFULLY);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }
}