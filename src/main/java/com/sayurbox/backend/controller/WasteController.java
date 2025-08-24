package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.JobSheetDto;
import com.sayurbox.backend.dto.PoBySkuIdDto;
import com.sayurbox.backend.dto.RowValidInvSummariesDto;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.request.PoSkuInfoIdRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.InventoryService;
import com.sayurbox.backend.service.SyncService;
import com.sayurbox.backend.service.UploadService;
import com.sayurbox.backend.service.WasteService;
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
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

import static com.sayurbox.backend.util.Constants.*;

@RestController
@RequestMapping(WASTE_CONTROLLER_URL)
public class WasteController {
    private static final Logger LOGGER = LoggerFactory.getLogger(WasteController.class);

    @Autowired
    private WasteService wasteService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private SyncService syncService;

    @Autowired
    private UploadService uploadService;

    @Operation(
            summary = "Waste Unfinished Entries",
            description = "Display Waste Unfinished Entries for logged user",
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
            return new DataResponse(true, wasteService.getUnfinishedEntries(email));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Save a Waste",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/save")
    public GenericResponse saveWaste(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);

            JobSheetDto staging = wasteService.saveWaste(jobPostRequest.getJobPost(), email);
            return new DataResponse(Utilities.isNotBlank(staging), staging);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Submit a Waste",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/submit")
    public GenericResponse submitWaste(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);

            JobSheetDto jobPost = jobPostRequest.getJobPost();

            JobPostResponse submitWaste = wasteService.submitWaste(jobPostRequest, email);

            if (Boolean.TRUE.equals(submitWaste.getIsSuccess())) {
                // sync sku after submit
                List<String> skuIds = wasteService.getListSkuUuid(jobPost);
                Runnable syncRunnable = new SyncSkusRunnable(syncService, jobPost.getWarehouseSource(), skuIds, email, CODE_TRANSACTION_WASTE);
                Thread syncThread = new Thread(syncRunnable);
                syncThread.start();
            }


            return new DataResponse(submitWaste.getIsSuccess(), submitWaste.getJobPost(), submitWaste.getMessage(), submitWaste.getIsSubmitted());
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
    public GenericResponse getPoBySkuId(@RequestParam(name = "warehouseUuid") String warehouseUuid, @RequestParam(name = "skuId") String skuId, HttpServletResponse response) {
        try {
            PoBySkuIdDto poBySkuId = wasteService.getPoBySkuId(warehouseUuid, skuId);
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
    public GenericResponse rowValidationUpload(@RequestBody PoSkuInfoIdRequest poSkuInfoIdRequest, HttpServletResponse response) {
        try {

            List<RowValidInvSummariesDto> listResponse = wasteService.rowValidationInvSummaries(poSkuInfoIdRequest.getData());
            return new DataResponse(true, listResponse);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Discard a Waste job",
            description = "Discard an unfinished entry or saved waste job",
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
            InvStagingJob job = inventoryService.getJob(jobId, CODE_TRANSACTION_WASTE);
            if (job == null) {
                return new GenericResponse(false, String.format(MESSAGE_WASTE_JOB_NOT_FOUND, jobId));
            }

            if (job.getStatus() == 1) {
                return new GenericResponse(false, String.format(MESSAGE_WASTE_JOB_ALREADY_SUBMITTED, jobId));
            }

            List<InvStaging> stagings = inventoryService.getStagingsByJob(job);
            if (Utilities.isNotBlank(stagings)) {
                inventoryService.deleteStagings(stagings);
            }

            inventoryService.deleteJob(job);

            return new GenericResponse(true, String.format(MESSAGE_WASTE_JOB_SUCCESSFULLY_DISCARDED, jobId));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "upload image to s3",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/uploadImages", consumes = {"multipart/form-data"})
    @ResponseBody
    public GenericResponse uploadMultipleFiles(List<MultipartFile> files, HttpServletResponse response) {
        try {

            List<String> result = uploadService.uploadMultipleFiles(files, S3_WASTE_FOLDER);

            return new DataResponse(Utilities.isNotBlank(result), result);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Waste reload quantity",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/reload_quantity")
    public GenericResponse reloadQuantityWaste(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            JobSheetDto jobPost = jobPostRequest.getJobPost();
            var jobPostResponse = wasteService.reloadQuantity(jobPost);

            return new DataResponse(jobPostResponse.getIsSuccess(), jobPostResponse.getJobPost());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }
}
