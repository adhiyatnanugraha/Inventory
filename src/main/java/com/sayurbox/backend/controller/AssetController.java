package com.sayurbox.backend.controller;

import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.AssetService;
import com.sayurbox.backend.util.Utilities;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

import static com.sayurbox.backend.util.Constants.SESSION_ID;

@RestController
@RequestMapping("/asset")
public class AssetController {

    private static final Logger LOGGER = LoggerFactory.getLogger(StoragePalletController.class);

    @Autowired
    private AssetService assetService;

    @Operation(
            summary = "Get Asset Dashboard",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = true),
            }
    )
    @GetMapping(value = "/dashboard")
    @ResponseBody
    public GenericResponse getAssetDashboard(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = assetService.getAssetsDashboard(warehouseUuid);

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
            summary = "Get Total Assets Count",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = true),
            }
    )
    @GetMapping(value = "/total-count")
    @ResponseBody
    public GenericResponse getTotalAssetCount(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = assetService.getTotalAssetCount(warehouseUuid);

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
            summary = "Get Free Assets Count",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = true),
            }
    )
    @GetMapping(value = "/free-count")
    @ResponseBody
    public GenericResponse getFreeAssetCount(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = assetService.getFreeAssetCount(warehouseUuid);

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
            summary = "Get Used Assets Count",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = true),
            }
    )
    @GetMapping(value = "/used-count")
    @ResponseBody
    public GenericResponse getUsedAssetCount(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = assetService.getUsedAssetCount(warehouseUuid);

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
            summary = "Get Good Assets Count",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = true),
            }
    )
    @GetMapping(value = "/good-count")
    @ResponseBody
    public GenericResponse getGoodAssetCount(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = assetService.getGoodAssetCount(warehouseUuid);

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
            summary = "Get Bad Assets Count",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = true),
            }
    )
    @GetMapping(value = "/bad-count")
    @ResponseBody
    public GenericResponse getBadAssetCount(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var result = assetService.getBadAssetCount(warehouseUuid);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }

            return new DataResponse(true, result);

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }





}
