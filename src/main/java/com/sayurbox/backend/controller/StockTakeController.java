package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.JobSheetDto;
import com.sayurbox.backend.dto.PoBySkuIdDto;
import com.sayurbox.backend.dto.PoItem;
import com.sayurbox.backend.dto.RowValidInvSummariesDto;
import com.sayurbox.backend.persistence.domain.InvStaging;
import com.sayurbox.backend.persistence.domain.InvStagingJob;
import com.sayurbox.backend.request.JobPostRequest;
import com.sayurbox.backend.request.JobPostResponse;
import com.sayurbox.backend.request.PoSkuInfoIdRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.InventoryService;
import com.sayurbox.backend.service.StockTakeService;
import com.sayurbox.backend.service.SyncService;
import com.sayurbox.backend.service.UploadService;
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
@RequestMapping(STOCKTAKE_CONTROLLER_URL)
public class StockTakeController {
    private static final Logger LOGGER = LoggerFactory.getLogger(StockTakeController.class);

    @Autowired
    private StockTakeService stockTakeService;
    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private SyncService syncService;
    @Autowired
    private UploadService uploadService;

    @Operation(
            summary = "Stock Take Unfinished Entries",
            description = "Display Stock Take Unfinished Entries for logged user",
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
            return new DataResponse(true, stockTakeService.getUnfinishedEntries(email));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Save a Stock Take",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/save")
    public GenericResponse saveStockTake(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            var email = ThreadContext.get(USER_EMAIL);

            JobSheetDto staging = stockTakeService.saveStockTake(jobPostRequest.getJobPost(), email);

            return new DataResponse(Utilities.isNotBlank(staging), staging);

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Submit a Stock Take",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/submit")
    public GenericResponse submitStockTake(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);
            JobSheetDto jobPost = jobPostRequest.getJobPost();

            JobPostResponse jobResponse = stockTakeService.submitStockTake(jobPostRequest, email);
            LOGGER.info("job response result:{}", jobResponse);

            if (Boolean.TRUE.equals(jobResponse.getIsSuccess())) {
                List<String> skuIds = stockTakeService.getListSkuUuid(jobPost);
                Runnable syncRunnable = new SyncSkusRunnable(syncService, jobPost.getWarehouseSource(), skuIds, email, CODE_TRANSACTION_STOCK_TAKE);
                Thread syncThread = new Thread(syncRunnable);
                syncThread.start();
            }


            return new DataResponse(jobResponse.getIsSuccess(), jobResponse.getJobPost(), jobResponse.getMessage(), jobResponse.getIsSubmitted());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get Stock Take PO by SKU Id",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse Uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "areaId", description = "Area Id", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "skuId", description = "SKU Id", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "zeroQuantity", description = "enable Quantity Zero or More", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = {"/poBySkuId"})
    @ResponseBody
    public GenericResponse getStockTakePoBySkuId(@RequestParam(name = "warehouseUuid") String warehouseUuid,
                                                 @RequestParam(name = "areaId") Long areaId,
                                                 @RequestParam(name = "skuId") String skuId,
                                                 @RequestParam(name = "zeroQuantity", required = false, defaultValue = "false") Boolean zeroQuantity,
                                                 HttpServletResponse response) {
        try {
            PoBySkuIdDto poBySkuId = stockTakeService.getPoBySkuId(warehouseUuid, areaId, skuId, zeroQuantity,null);

            return new DataResponse(true, poBySkuId);

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get Stock Take PO by SKU Id and uom",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse Uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "areaId", description = "Area Id", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "skuId", description = "SKU Id", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "uom", description = "uom", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "zeroQuantity", description = "enable Quantity Zero or More", in = ParameterIn.QUERY)
            }
    )
    @GetMapping(value = {"/poBySkuIdUom"})
    @ResponseBody
    public GenericResponse getStockTakePoBySkuIdUom(@RequestParam(name = "warehouseUuid") String warehouseUuid,
                                                 @RequestParam(name = "areaId") Long areaId,
                                                 @RequestParam(name = "skuId") String skuId,
                                                    @RequestParam(name = "uom") String uom,
                                                 @RequestParam(name = "zeroQuantity", required = false, defaultValue = "false") Boolean zeroQuantity,
                                                 HttpServletResponse response) {
        try {
            PoBySkuIdDto poBySkuId = stockTakeService.getPoBySkuId(warehouseUuid, areaId, skuId, zeroQuantity,uom);

            return new DataResponse(true, poBySkuId);

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get Stock Take PO's by WMS PO SKU Code",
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
            List<PoItem> poBySkuId = stockTakeService.getPoByPoSkuCode(warehouseUuid, areaId, wmsPoSkuCode);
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

            List<RowValidInvSummariesDto> listResponse = stockTakeService.rowValidationInvSummaries(poSkuInfoIdRequest.getData());
            return new DataResponse(true, listResponse);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Discard a Stock Take job",
            description = "Discard an unfinished entry or saved Stock Take job",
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
            InvStagingJob job = inventoryService.getJob(jobId, CODE_TRANSACTION_STOCK_TAKE);
            if (job == null) {
                return new GenericResponse(false, String.format(MESSAGE_STOCK_TAKE_JOB_NOT_FOUND, jobId));
            }

            if (job.getStatus() == 1) {
                return new GenericResponse(false, String.format(MESSAGE_STOCK_TAKE_JOB_ALREADY_SUBMITTED, jobId));
            }

            List<InvStaging> stagings = inventoryService.getStagingsByJob(job);
            if (Utilities.isNotBlank(stagings)) {
                inventoryService.deleteStagings(stagings);
            }

            inventoryService.deleteJob(job);

            return new GenericResponse(true, String.format(MESSAGE_STOCK_TAKE_JOB_SUCCESSFULLY_DISCARDED, jobId));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Stock take reload quantity",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/reload_quantity")
    public GenericResponse reloadQuantityStockTake(@RequestBody JobPostRequest jobPostRequest, HttpServletResponse response) {

        try {
            JobSheetDto jobPost = jobPostRequest.getJobPost();
            var jobPostResponse = stockTakeService.reloadQuantity(jobPost);

            return new DataResponse(jobPostResponse.getIsSuccess(), jobPostResponse.getJobPost());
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

            List<String> result = uploadService.uploadMultipleFiles(files, S3_STOCKTAKE_FOLDER);

            return new DataResponse(Utilities.isNotBlank(result), result);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


}
