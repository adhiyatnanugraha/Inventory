package com.sayurbox.backend.controller;

import com.sayurbox.backend.request.StorageContainerRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.response.PaginationResponse;
import com.sayurbox.backend.service.StorageContainerService;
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
import static com.sayurbox.backend.util.Constants.STORAGECONTAINER_CONTROLLER_URL;

@RestController
@RequestMapping(STORAGECONTAINER_CONTROLLER_URL)
public class StorageContainerController {
    private static final Logger LOGGER = LoggerFactory.getLogger(StorageContainerController.class);

    @Autowired
    private StorageContainerService storageContainerService;

    @Operation(
            summary = "submit new container",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = {"/submit"})
    @ResponseBody
    public GenericResponse submitContainer(@RequestBody StorageContainerRequest payload, HttpServletResponse response) {
        try {
//            String createdBy = ThreadContext.get(USER_EMAIL);
            String createdBy = Constants.CREATED_BY_SYSTEM;

            var result = storageContainerService.submit(payload,createdBy);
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
            summary = "Get container by code",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "code", description = "container code", in = ParameterIn.PATH, required = true)

            }
    )
    @GetMapping(value = {"/{code}"})
    @ResponseBody
    public GenericResponse getAllContainer(@PathVariable String code, HttpServletResponse response) {
        try {

            var result = storageContainerService.getContainerSummariesDetail(code);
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
            summary = "Get container summaries",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "warehouseUuid", description = "Warehouse UUID", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "search", description = "Search Keyword", in = ParameterIn.QUERY, required = true),
                    @Parameter(name = "page", description = "Page", in = ParameterIn.QUERY, required = true)

            }
    )
    @GetMapping(value = "/summaries")
    @ResponseBody
    public GenericResponse getContainerSummaries(@RequestParam String warehouseUuid,
                                                 @RequestParam String search,
                                                 @RequestParam Integer page,
                                                 HttpServletResponse response) {
        try {
            var result = storageContainerService.getContainerSummaries(warehouseUuid, search, page);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new PaginationResponse(false, "",HttpStatus.NOT_FOUND.name(), 0L);
            }

            var totalEntries = storageContainerService.getTotalEntriesContainer(warehouseUuid, search);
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
            summary = "Delete container by code",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "code", description = "container code", in = ParameterIn.PATH, required = true)

            }
    )
    @DeleteMapping(value = "/{code}")
    @ResponseBody
    public GenericResponse deleteContainer(@PathVariable String code, HttpServletResponse response) {
        try {
            var result = storageContainerService.deleteContainer(code);

            if(!result) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new DataResponse(false, "",HttpStatus.NOT_FOUND.name());
            }
            return new DataResponse(result, null, "Succesfully delete the container");

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }





}
