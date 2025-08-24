package com.sayurbox.backend.controller;

import com.sayurbox.backend.dto.WarehousesDto;
import com.sayurbox.backend.exceptions.ErrorException;
import com.sayurbox.backend.persistence.domain.InvMenuAccess;
import com.sayurbox.backend.persistence.domain.InvUser;
import com.sayurbox.backend.persistence.domain.InvUserCategory;
import com.sayurbox.backend.request.InvUserRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.response.ValidateUserResponse;
import com.sayurbox.backend.service.*;
import com.sayurbox.backend.util.UserInfo;
import com.sayurbox.backend.util.Utilities;
import com.sayurbox.backend.validator.UserControllerRequestValidator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.ThreadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;

import java.util.ArrayList;
import java.util.List;

import static com.sayurbox.backend.util.Constants.*;

@Controller
@RequestMapping("/user")
public class UserController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private UserControllerRequestValidator requestValidator;

    @Autowired
    private UserSessionServiceV2 userSessionService;

    @Autowired
    private OssService ossService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private HttpService httpService;

    @Autowired
    private WarehouseService warehouseService;

    @Operation(
            summary = "Validate user session to WMS",
            description = "Validate user session using 'sessionId' from WMS",
            parameters = {
                    @Parameter(name = "sessionId", description = "WMS User Session ID", in = ParameterIn.QUERY, required = true)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response",
                            content = {
                                    @Content(schema = @Schema(implementation = ValidateUserResponse.class))
                            }
                    )
            }
    )
    @GetMapping(value = {"/validate"})
    @ResponseBody
    public GenericResponse validateUser(@RequestParam(name = "sessionId") String wmsSessionId, HttpServletResponse response) {
        try {
            LOGGER.info("wmsSessionId : {}", wmsSessionId);
            if (Utilities.isBlank(wmsSessionId)) {
                return new GenericResponse(false, MESSAGE_SESSIONID_PROVIDE);
            }

            ValidateUserResponse userResponse = userService.validateUserSessionWms(wmsSessionId);
            String role;
            String warehouseTypeName;
            List<String> categories = new ArrayList<>();
            List<String> modules = new ArrayList<>();
            if (Boolean.TRUE.equals(userResponse.getIsSuccess())) {
                var sessionId = "";

                if (Boolean.TRUE.equals(userSessionService.checkEmail(userResponse.getEmail()))) {
                    sessionId = userSessionService.getSessionForEmail(userResponse.getEmail());
                }

                InvUser invUser = userService.isUserExist(userResponse.getEmail());
                if (invUser == null) {
                    return new GenericResponse(false, String.format(MESSAGE_USER_IS_NOT_REGISTERED, userResponse.getEmail()));
                }

                role = Utilities.isNotBlank(invUser.getRole()) ? invUser.getRole() : OPERATOR_TEXT;

                WarehousesDto warehousesDto = warehouseService.getWarehouseFromOss(userResponse.getWarehouseUuid());
                warehouseTypeName = warehousesDto != null ? warehousesDto.getWarehouseTypeName() : null;

                List<InvUserCategory> userCategories = userService.getUserCategories(invUser);
                if (Utilities.isNotBlank(userCategories)) {
                    for (InvUserCategory category : userCategories) {
                        categories.add(category.getCategoryUuid());
                    }
                }

                List<InvMenuAccess> menuAccesses = userService.getUserMenus(invUser);
                if (Utilities.isNotBlank(menuAccesses)) {
                    for (InvMenuAccess menuAccess : menuAccesses) {
                        modules.add(menuAccess.getMenuCode());
                    }
                }

                UserInfo userInfo;
                if (StringUtils.isBlank(sessionId) || Boolean.FALSE.equals(userSessionService.checkUserSession(sessionId))) {
                    userInfo = new UserInfo();
                    userInfo.setEmail(userResponse.getEmail());
                    userInfo.setRole(role);
                    userInfo.setWarehouseUuid(userResponse.getWarehouseUuid());
                    userInfo.setWarehouseCode(userResponse.getWarehouseCode());
                    userInfo.setWarehouseName(userResponse.getWarehouseName());
                    userInfo.setWarehouseTypeName(warehouseTypeName);
                    userInfo.setWmsSessionId(wmsSessionId);
                    userInfo.setCategories(categories);
                    userInfo.setModules(modules);

                    sessionId = Utilities.generateRandomString(12);
                    boolean isSuccess = userSessionService.addUserSession(sessionId, userInfo);
                    if (!isSuccess) {
                        response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                        return new GenericResponse(false, "Not able to save session in cache. Try again.");
                    }
                } else {
                    userInfo = userSessionService.getUserInfoForSession(sessionId);
                    if (userInfo != null) {
                        userInfo.setWmsSessionId(wmsSessionId);
                        boolean isSuccess = userSessionService.addUserSession(sessionId, userInfo);
                        if (isSuccess) {
                            LOGGER.info("Updating WMS Session ID for user '{}'", userInfo.getEmail());
                        }
                    }
                }

                response.addHeader(SESSION_ID, sessionId);
                response.addHeader("Access-Control-Expose-Headers", SESSION_ID);
                userResponse.setWmsSessionId(wmsSessionId);
                userResponse.setRole(role);
                userResponse.setWarehouseTypeName(warehouseTypeName);
                userResponse.setCategories(categories);
                userResponse.setModules(modules);
                return userResponse;
            } else {
                return new GenericResponse(false, userResponse.getMessage());
            }
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "check session",
            description = " check session using 'sessionId'",
            parameters = {
                    @Parameter(name = "sessionId", description = "Inventory Session ID", in = ParameterIn.QUERY, required = true)
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Success response",
                            content = {
                                    @Content(schema = @Schema(implementation = ValidateUserResponse.class))
                            }
                    )
            }
    )
    @GetMapping(value = {"/checkSession"})
    @ResponseBody
    public GenericResponse checkSession(@RequestParam(name = "sessionId") String sessionId, HttpServletResponse response) {
        try {
            LOGGER.info("sessionId : {}", sessionId);
            if (Utilities.isBlank(sessionId)) {
                return new DataResponse(false, MESSAGE_SESSIONID_PROVIDE);
            }

            if (Boolean.FALSE.equals(userSessionService.checkUserSession(sessionId))) {
                return new DataResponse(false, MESSAGE_SESSIONID_UNAUTHORIZED);
            }

            String email = userSessionService.getEmailForSession(sessionId);
            return new DataResponse(true, email);

        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


    @Operation(
            summary = "Sign Out a user",
            description = "Sign Out a user and remove their session",
            parameters = {
                    @Parameter(name = "email", description = "User Email", in = ParameterIn.QUERY, required = true)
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
    @GetMapping(value = {"/signOut"})
    @ResponseBody
    public GenericResponse signOut(@RequestParam String email, HttpServletResponse response) {
        try {
            boolean resp = userSessionService.deleteUserEmailFromCache(email);
            if (resp) {
                GenericResponse gResp = userService.signOutUserWms(email);
                LOGGER.info("signOut gResp : {}", gResp);

                return new GenericResponse(true, "Sign out successful.");
            } else {
                throw new ErrorException("Not able to sign out. Please retry.");
            }
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }






}
