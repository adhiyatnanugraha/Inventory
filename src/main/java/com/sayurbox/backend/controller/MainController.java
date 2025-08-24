package com.sayurbox.backend.controller;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.sayurbox.backend.service.UserSessionServiceV2;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.sayurbox.backend.response.GenericResponse;

import javax.sql.DataSource;

@RestController
@RequestMapping("/")
public class MainController {
    private static final Logger LOGGER = LoggerFactory.getLogger(MainController.class);

    @Autowired
    private UserSessionServiceV2 userSessionService;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private BuildProperties buildProperties;

    @Operation(
            summary = "Checking and ping application",
            description = "Checking root application and ping few services",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response"
                    )
            }
    )
    @GetMapping(value = {"/", "/ping"})
    @ResponseBody
    public GenericResponse ping() {
        try (var connection = dataSource.getConnection()) {
            PreparedStatement ps = connection.prepareStatement("SELECT 1 FROM DUAL");
            try (ResultSet rs = ps.executeQuery()) {
                if (!LOGGER.isDebugEnabled()) {
                    LOGGER.info("Select {}", rs);
                }
            }
        } catch (Exception e) {
            return new GenericResponse(false, "Error in db connection");
        }

        try {
            LOGGER.info("Checking Redis connection.");
            userSessionService.checkConnection();
        } catch (Exception e) {
            LOGGER.error("Error Redis Connection.", e);
            return new GenericResponse(false, "Error in redis connection");
        }

        return new GenericResponse(true, "Service is running fine.", buildProperties.getVersion());
    }

    @Operation(
            summary = "Test error",
            description = "Test error end-point",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response"
                    )
            }
    )
    @GetMapping(value = "/test/error")
    public GenericResponse testError(@RequestParam(required = false, defaultValue = "false") Boolean error) throws InterruptedException {
        if (error == Boolean.TRUE) {
            Thread.sleep(2000);
            throw new IllegalStateException("There's an unexpected error!");
        }

        return new GenericResponse(true, "Service is running fine. What is the problem?", buildProperties.getVersion());
    }

    @Operation(
            summary = "Test status",
            description = "Test HTTP status end-point",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response"
                    )
            }
    )
    @GetMapping(value = "/test/status")
    public ResponseEntity<GenericResponse> testStatus(@RequestParam(required = false) Integer status) throws InterruptedException {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        if (status != null) {
            GenericResponse response = new GenericResponse((String.valueOf(status).startsWith("2")), "The status is " + status, buildProperties.getVersion());
            if (String.valueOf(status).startsWith("1")) {
                return new ResponseEntity<>(response, httpHeaders, HttpStatus.CONTINUE);
            } else if (String.valueOf(status).startsWith("2")) {
                return new ResponseEntity<>(response, httpHeaders, HttpStatus.OK);
            } else if (String.valueOf(status).startsWith("3")) {
                return new ResponseEntity<>(response, httpHeaders, HttpStatus.MULTIPLE_CHOICES);
            } else if (String.valueOf(status).startsWith("4")) {
                if (status == HttpStatus.BAD_REQUEST.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.BAD_REQUEST);
                } else if (status == HttpStatus.UNAUTHORIZED.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.UNAUTHORIZED);
                } else if (status == HttpStatus.FORBIDDEN.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.FORBIDDEN);
                } else if (status == HttpStatus.NOT_FOUND.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.NOT_FOUND);
                } else if (status == HttpStatus.METHOD_NOT_ALLOWED.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.METHOD_NOT_ALLOWED);
                } else if (status == HttpStatus.REQUEST_TIMEOUT.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.REQUEST_TIMEOUT);
                } else {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.BAD_REQUEST);
                }
            } else if (String.valueOf(status).startsWith("5")) {
                if (status == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.INTERNAL_SERVER_ERROR);
                } else if (status == HttpStatus.NOT_IMPLEMENTED.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.NOT_IMPLEMENTED);
                } else if (status == HttpStatus.BAD_GATEWAY.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.BAD_GATEWAY);
                } else if (status == HttpStatus.SERVICE_UNAVAILABLE.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.SERVICE_UNAVAILABLE);
                } else if (status == HttpStatus.GATEWAY_TIMEOUT.value()) {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.GATEWAY_TIMEOUT);
                } else {
                    return new ResponseEntity<>(response, httpHeaders, HttpStatus.INTERNAL_SERVER_ERROR);
                }
            } else {
                Thread.sleep(2000);
                throw new IllegalStateException("Invalid status " + status + "!");
            }
        } else {
            return new ResponseEntity<>(new GenericResponse(true, "Service is running fine.", buildProperties.getVersion()), httpHeaders, HttpStatus.OK);
        }
    }
}
