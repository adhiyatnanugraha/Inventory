package com.sayurbox.backend.controller;

import com.sayurbox.backend.request.InvUserRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;

import com.sayurbox.backend.service.*;

import com.sayurbox.backend.util.Utilities;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;

import org.apache.logging.log4j.ThreadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;


import static com.sayurbox.backend.util.Constants.*;

@Controller
@RequestMapping(USERMANAGEMENT_CONTROLLER_URL)
public class UserManagementController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserManagementController.class);

    @Autowired
    private UserService userService;



    @Operation(
            summary = "Create user",
            description = "Create new user",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = "/submit")
    @ResponseBody
    public GenericResponse createNewUser(@RequestBody InvUserRequest userRequest, HttpServletResponse response) {
        try {
            String createdBy = ThreadContext.get(USER_EMAIL);


            if (Utilities.isBlank(userRequest)) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new DataResponse(false, null, "payload is not valid");
            }

            if (Utilities.isBlank(userRequest.getEmail())) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new DataResponse(false, null, "email required");
            }

            if (Utilities.isBlank(userRequest.getModules()) || userRequest.getModules().isEmpty()) {
                LOGGER.info("module access size:{}", userRequest.getModules().size());
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new DataResponse(false, null, "modules required");
            }

            if (Utilities.isBlank(userRequest.getCategories()) || userRequest.getCategories().isEmpty()) {
                LOGGER.info("category access size:{}", userRequest.getCategories().size());
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new DataResponse(false, null, "categories required");
            }


            return userService.saveUser(userRequest, createdBy);

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


    @Operation(
            summary = "Search inventory user by email",
            description = "Search inventory user by email",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "search", description = "Search Keyword", in = ParameterIn.QUERY, required = false),
                    @Parameter(name = "page", description = "page", in = ParameterIn.QUERY, required = false)
            }
    )
    @GetMapping(value = "/email")
    @ResponseBody
    public GenericResponse getListUser(@RequestParam(required = false) String search,@RequestParam(required = false) Integer page,
                                       HttpServletResponse response) {
        try {
              if(Utilities.isBlank(page))
                  page = 0;

              var result = userService.getUser(search.trim(),page);

              if(result.getTotalEntries() < 1)
              {
                  response.setStatus(HttpStatus.NOT_FOUND.value());
                  return new DataResponse(false,null,"User not found");
              }

              return result;
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }





}
