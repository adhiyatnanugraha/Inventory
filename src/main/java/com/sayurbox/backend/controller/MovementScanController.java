package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.MovementScanDto;
import com.sayurbox.backend.dto.UpdatedStorageDto;
import com.sayurbox.backend.request.SaveTargetMovementScanRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;

import com.sayurbox.backend.service.MovementScanService;
import com.sayurbox.backend.service.SyncService;
import com.sayurbox.backend.thread.SyncSkusRunnable;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import org.apache.logging.log4j.ThreadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

import static com.sayurbox.backend.util.Constants.USER_EMAIL;

@RestController
@RequestMapping(value = "/movement-scan/")
public class MovementScanController {

    private static final Logger LOGGER = LoggerFactory.getLogger(StoragePalletController.class);

    @Autowired
    private MovementScanService movementScanService;

    @Autowired
    private SyncService syncService;


    @Operation(
            summary = "Get item by code",
            parameters = {
                    @Parameter(name = "code", description = "item code", in = ParameterIn.PATH, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "warehouse uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "scanFor", description = "scan for (destination/source)", in = ParameterIn.QUERY, required = false),
                    @Parameter(name = "targetMovementId", description = "target movement id", in = ParameterIn.QUERY, required = false)
            }
    )
    @GetMapping(value = "/{code}")
    @ResponseBody
    public GenericResponse scanItemByCode(@PathVariable String code, @RequestParam String warehouseUuid,
                                          @RequestParam(required = false) Long targetMovementId,
                                          @RequestParam(required = false) String scanFor, // FE send scan item for "destination" or "source"
                                          HttpServletResponse response) {
        try {
            var result = movementScanService.scanItemByCode(code,warehouseUuid, targetMovementId, scanFor);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }
            if(!result.getIsSuccess()) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return result;
            }
            response.setStatus(HttpStatus.OK.value());
            return result;

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Save movement scan",
            parameters = {
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )
    @PostMapping(value = "/save")
    @ResponseBody
    public GenericResponse saveMovementScan(@RequestBody MovementScanDto payload, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);
            var result = movementScanService.saveMovementScan(payload, email);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }
            if(result.getIsSuccess()) {
                var data = (MovementScanDto) result.getData();
                var jobId = data.getJobId();
                new Thread(()->{
                    payload.setJobId(jobId);
                    movementScanService.updateInTransitStorage(payload, email, "save");
                }).start();
            }

            return result;

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }
    @Operation(
            summary = "Submit movement scan",
            parameters = {
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )
    @PostMapping(value = "/submit")
    @ResponseBody
    public GenericResponse submitMovementScan(@RequestBody MovementScanDto payload, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);
            var result = movementScanService.submitMovementScan(payload, email);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }

            if(result.getIsSuccess()) {
                var updatedStorageFromSubmit = (UpdatedStorageDto) result.getData();
                new Thread(()-> {
                    var inTransitResult = movementScanService.updateInTransitStorage(payload, email, "submit");
                    if(Utilities.isNotBlank(inTransitResult)){
                        if(inTransitResult.getIsSuccess()) {
                            var updatedStorageFromInTransit = (UpdatedStorageDto) inTransitResult.getData();
                            movementScanService.updateStorageStatus(payload.getWarehouseUuid(), updatedStorageFromInTransit);
                        }
                    }
                    movementScanService.updateStorageStatus(payload.getWarehouseUuid(), updatedStorageFromSubmit);
                }).start();
                new Thread(()-> {
                    movementScanService.updateTargetMovement(payload, email);
                }).start();
            }

            if(result.getIsSuccess()) {
                var skuIds = movementScanService.getListSkuUuids(payload);
                Runnable syncRunnable = new SyncSkusRunnable(syncService, payload.getWarehouseUuid(), skuIds, email,
                        Constants.CODE_TRANSACTION_STOCK_MOVEMENT);
                Thread syncThread = new Thread(syncRunnable);
                syncThread.start();
            }

            movementScanService.updateTargetMovement(payload, email);


            return result;
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get paused movement summaries",
            parameters = {
                    @Parameter(name = "warehouseUuid", description = "warehouse uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "page", description = "page", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )
    @GetMapping(value = "/paused-summaries")
    @ResponseBody
    public GenericResponse getPausedMovementSummaries(@RequestParam String warehouseUuid,
            @RequestParam int page, HttpServletResponse response) {
        try {
            var result = movementScanService.getPausedMovement(warehouseUuid, page);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }

            return result;

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }
    @Operation(
            summary = "Get history movement summaries",
            parameters = {
                    @Parameter(name = "warehouseUuid", description = "warehouse uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "page", description = "page", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )
    @GetMapping(value = "/history-summaries")
    @ResponseBody
    public GenericResponse getHistoryMovementSummaries(@RequestParam String warehouseUuid,
                                                      @RequestParam int page, HttpServletResponse response) {
        try {
            var result = movementScanService.getHistoryMovement(warehouseUuid, page);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }

            return result;

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get paused Detail",
            parameters = {
                    @Parameter(name = "job id", description = "job id", in = ParameterIn.PATH, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )

    @GetMapping(value = "/paused-detail/{jobId}")
    @ResponseBody
    public GenericResponse getPausedMovementDetail(@PathVariable Long jobId,
                                                      HttpServletResponse response) {
        try {
            var result = movementScanService.getDetailPausedMovement(jobId);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }



            return new DataResponse(true, result);

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get paused movement count",
            parameters = {
                    @Parameter(name = "warehouseUuid", description = "warehouse uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )
    @GetMapping(value = "/paused-count")
    @ResponseBody
    public GenericResponse getPausedMovementCount(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = movementScanService.countPausedMovement(warehouseUuid);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }
            return new DataResponse(true, result);

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Discard paused movement",
            parameters = {
                    @Parameter(name = "job Id", description = "paused movement job id", in = ParameterIn.PATH, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true)
            }
    )
    @DeleteMapping(value = "/discard/{jobId}")
    @ResponseBody
    public GenericResponse discardPausedMovement(@PathVariable Long jobId, HttpServletResponse response) {
        try {
            var responseDelete = movementScanService.discardPausedMovement(jobId);
            var email = ThreadContext.get(USER_EMAIL);
            if(responseDelete.getIsSuccess()) {
                new Thread(()-> {
                    var payload = new MovementScanDto();
                    payload.setJobId(jobId);
                    movementScanService.updateInTransitStorage(payload, email, "discard");
                }).start();
            }

            if(Utilities.isBlank(responseDelete)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }
            return responseDelete;

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


    @Operation(
            summary = "Save target movement",
            parameters = {
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/target-movement/save")
    @ResponseBody
    public GenericResponse saveTargetMovement(@RequestBody SaveTargetMovementScanRequest payload, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);

            var result = movementScanService.saveTargetMovementScan(payload.getData(), email);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }

            return new DataResponse(true, result, HttpStatus.CREATED.name());
        } catch (Exception e) {
            return Utilities.errorResponse(e,response, LOGGER);
        }
    }

    @Operation(
            summary = "Get target movement summaries",
            parameters = {
                    @Parameter(name = "warehouseUuid", description = "warehouse uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "page", description = "page", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )
    @GetMapping(value = "/target-movement-summaries")
    @ResponseBody
    public GenericResponse getTargetMovementSummaries(@RequestParam int page, @RequestParam String warehouseUuid,
                                                      HttpServletResponse response) {
        try {
            var result = movementScanService.getTargetMovementScanSummaries(warehouseUuid, page);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }

            return result;

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }

    }

    @Operation(
            summary = "Get target movement count",
            parameters = {
                    @Parameter(name = "warehouseUuid", description = "warehouse uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )
    @GetMapping(value = "/target-movement-count")
    @ResponseBody
    public GenericResponse getTargetMovementCount(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = movementScanService.countTargetMovement(warehouseUuid);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }

            return new DataResponse(true, result, HttpStatus.OK.name());

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


    @Operation(
            summary = "Get target movement percentage",
            parameters = {
                    @Parameter(name = "warehouseUuid", description = "warehouse uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )
    @GetMapping(value = "/target-movement-percentage")
    @ResponseBody
    public GenericResponse getTargetMovementPercentage(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = movementScanService.percentageTargetMovement(warehouseUuid);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }

            return new DataResponse(true, result, HttpStatus.OK.name());

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get outstanding count",
            parameters = {
                    @Parameter(name = "warehouseUuid", description = "warehouse uuid", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "session-id", description = "session", in = ParameterIn.HEADER, required = true),
            }
    )
    @GetMapping(value = "/outstanding-count")
    @ResponseBody
    public GenericResponse getOutstandingCount(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = movementScanService.countOutstanding(warehouseUuid);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }

            return new DataResponse(true, result, HttpStatus.OK.name());

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


}
