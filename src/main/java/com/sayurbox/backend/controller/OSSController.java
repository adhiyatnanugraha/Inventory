package com.sayurbox.backend.controller;

import com.sayurbox.backend.request.SkuNumberRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.InventoryService;
import com.sayurbox.backend.service.OssService;
import com.sayurbox.backend.util.Utilities;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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
@RequestMapping("/oss")
public class OSSController {
    private static final Logger LOGGER = LoggerFactory.getLogger(OSSController.class);

    @Autowired
    private OssService ossService;

    @Autowired
    private InventoryService inventoryService;

    @Operation(
            summary = "List of warehouses",
            description = "List of available warehouses",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response"
                    )
            }
    )
    @GetMapping(value = {"/warehouses"})
    @ResponseBody
    public GenericResponse getWarehouses(HttpServletResponse response) {
        try {
            return new DataResponse(true, ossService.getWarehouseList());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of SKUs",
            description = "List of available SKUs",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response"
                    )
            }
    )
    @GetMapping(value = {"/skus"})
    @ResponseBody
    public GenericResponse getSkuSummaries(@RequestParam(name = "warehouseUuid") String warehouseUuid,
                                           @RequestParam(name = "areaId") Long areaId,
                                           @RequestParam(name = "email", required = false) String email,
                                           @RequestParam(name = "desc", required = false) String desc,
                                           @RequestParam(name = "categoryUuid", defaultValue = "", required = false) List<String> categoryUuids,
                                           @RequestParam(name = "transaction", required = false) String transaction,
                                           @RequestParam(name = "haveTargetRepack", required = false, defaultValue = "false") Boolean haveTargetRepack,
                                           @RequestParam(name = "haveTargetMovement", required = false, defaultValue = "false") Boolean haveTargetMovement,
                                           @RequestParam(name = "skuBarcode", required = false) String skuBarcode,
                                           @RequestParam(name = "isInactive", required = false) Boolean isInactive,
                                           HttpServletResponse response) {
        try {
            if (Utilities.isNotBlank(transaction) && transaction.equalsIgnoreCase(CODE_TRANSACTION_WASTE)) {
                return new DataResponse(true, inventoryService.searchWasteSkuSummaries(warehouseUuid, areaId, desc, categoryUuids, haveTargetRepack, haveTargetMovement, email, skuBarcode, (isInactive != null ? !isInactive : null)));
            } else {
                if (areaId > 0)
                    return new DataResponse(true, inventoryService.searchSkuSummaries(warehouseUuid, areaId, desc, categoryUuids, haveTargetRepack, haveTargetMovement, email, skuBarcode, (isInactive != null ? !isInactive : null)));
                else
                    return new GenericResponse(false, "Please provide area id.");
            }

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "filter sku by sku number",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = {"/skuByNumbers"})
    @ResponseBody
    public GenericResponse skuByNumbers(@RequestBody SkuNumberRequest skuByNumbers, HttpServletResponse response) {
        try {
            LOGGER.info("list size sku number:{}", skuByNumbers.getSkuList().size());
            return new DataResponse(true, ossService.getSkuByListSkuNumber(skuByNumbers.getSkuList()));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of SKU categories",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response"
                    )
            }
    )
    @GetMapping(value = {"/categories"})
    @ResponseBody
    public GenericResponse getCategories(HttpServletResponse response) {
        try {
            LOGGER.info("Categories size: {}", ossService.getCategoryList().size());
            return new DataResponse(true, ossService.getCategoryList());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @GetMapping(value = {"/skuSummariesByBarcode"})
    @ResponseBody
    public GenericResponse getSkuSummariesByBarcode(@RequestParam(name = "warehouseUuid") String warehouseUuid,
                                                    @RequestParam(name = "areaId") Long areaId,
                                                    @RequestParam(name = "skuBarcode", required = false) String skuBarcode,
                                                    HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);
            if (areaId > 0)
                return new DataResponse(true, inventoryService.searchSkuSummariesByBarcode(warehouseUuid, areaId, email, skuBarcode));
            else
                return new GenericResponse(false, "Please provide area id.");

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }
}
