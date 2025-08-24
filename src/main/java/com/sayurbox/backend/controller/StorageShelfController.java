package com.sayurbox.backend.controller;

import com.sayurbox.backend.request.StorageShelfRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.response.PaginationResponse;
import com.sayurbox.backend.service.StorageShelfService;
import com.sayurbox.backend.util.Constants;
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
import static com.sayurbox.backend.util.Constants.STORAGESHELF_CONTROLLER_URL;

@RestController
@RequestMapping(STORAGESHELF_CONTROLLER_URL)
public class StorageShelfController {
    private static final Logger LOGGER = LoggerFactory.getLogger(StorageShelfController.class);

    @Autowired
    private StorageShelfService storageShelfService;

    @Operation(
            summary = "submit new shelf",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = {"/submit"})
    @ResponseBody
    public GenericResponse submitShelf(@RequestBody StorageShelfRequest payload, HttpServletResponse response) {
        try {
            String createdBy = Constants.CREATED_BY_SYSTEM;

            var result = storageShelfService.submit(payload,createdBy);
            if(Utilities.isNotBlank(result)) {
                return new DataResponse(true, result);
            }
            else {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new DataResponse(false, "");
            }
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get shelf by code",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "code", description = "shelf code", in = ParameterIn.PATH, required = true)

            }
    )
    @GetMapping(value = {"/{code}"})
    @ResponseBody
    public GenericResponse getShelfSummariesDetail(@PathVariable String code, HttpServletResponse response) {
        try {

            var result = storageShelfService.getShelfSummariesDetail(code);
            if(Utilities.isNotBlank(result)) {
                return new DataResponse(true, result);
            }
            else {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get shelf summaries",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "search", description = "Search Keyword", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "page", description = "Page", in = ParameterIn.QUERY, required = true)

            }
    )
    @GetMapping(value = "/summaries")
    @ResponseBody
    public GenericResponse getShelfSummaries(@RequestParam String warehouseUuid,
                                                 @RequestParam String search,
                                                 @RequestParam Integer page,
                                                 HttpServletResponse response) {
        try {
            var result = storageShelfService.getShelfSummaries(warehouseUuid, search, page);
            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new PaginationResponse(false, "",HttpStatus.NOT_FOUND.name(), 0L);
            }

            var totalEntries = storageShelfService.getTotalEntriesShelf(warehouseUuid, search);
            if(Utilities.isBlank(totalEntries)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new PaginationResponse(false, "",HttpStatus.NOT_FOUND.name(), 0L);
            }

            return new PaginationResponse(true, result, totalEntries);

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Delete shelf by code",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "code", description = "shelf code", in = ParameterIn.PATH, required = true)

            }
    )
    @DeleteMapping(value = "/{code}")
    @ResponseBody
    public GenericResponse deleteShelf(@PathVariable String code, HttpServletResponse response) {
        try {
            var result = storageShelfService.deleteShelf(code);

            if(!result) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }
            return new DataResponse(result, null, "Succesfully delete the shelf");

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }



}
