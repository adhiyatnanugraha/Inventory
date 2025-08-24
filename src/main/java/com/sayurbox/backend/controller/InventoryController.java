package com.sayurbox.backend.controller;

import com.sayurbox.backend.persistence.dao.InvCodeDescriptionDao;
import com.sayurbox.backend.persistence.domain.InvCodeDescription;
import com.sayurbox.backend.request.SendToSlackRequest;
import com.sayurbox.backend.response.SendToSlackResponse;
import com.sayurbox.backend.service.InventoryService;
import com.sayurbox.backend.service.SyncService;
import com.sayurbox.backend.util.Constants;
import com.sayurbox.backend.util.Utilities;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.ThreadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;

import javax.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.Map;

import static com.sayurbox.backend.util.Constants.*;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    private static final Logger LOGGER = LoggerFactory.getLogger(InventoryController.class);

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private InvCodeDescriptionDao invCodeDescriptionDao;

    @Autowired
    private SyncService syncService;

    @Operation(
            summary = "List of grade for repacking purpose only",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/gradeRepacking"})
    @ResponseBody
    public GenericResponse getInventoryByGradeRepacking(@RequestParam(name = "skuId") String skuId, HttpServletResponse response) {
        try {
            return new DataResponse(true, inventoryService.getSkuGradesForRepacking(skuId));
        } catch (Exception e) {

            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of grade",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/grade"})
    @ResponseBody
    public GenericResponse getInventoryByGrade(@RequestParam(name = "skuId") String skuId, HttpServletResponse response) {
        try {
            return new DataResponse(true, inventoryService.getSkuGrades(skuId));
        } catch (Exception e) {

            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of warehouse area",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/warehouseArea"})
    @ResponseBody
    public GenericResponse getInventoryWarehouseArea(@RequestParam(name = "warehouseUuid", required = false) String warehouseUuid, HttpServletResponse response) {
        try {
            if (StringUtils.isEmpty(warehouseUuid))
                return new DataResponse(true, inventoryService.getAllWarehouseArea(false));
            else
                return new DataResponse(true, inventoryService.getAreaByWarehouseUuid(warehouseUuid, false));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get waste area by warehouse uuid",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/wasteArea"})
    @ResponseBody
    public GenericResponse getWasteAreaByWarehouseUuid(@RequestParam(name = "warehouseUuid", required = true) String warehouseUuid, HttpServletResponse response) {
        try {
            if (StringUtils.isEmpty(warehouseUuid))
                return new DataResponse(false, MESSAGE_WAREHOUSEID_NOTFOUND);
            else
                return new DataResponse(true, inventoryService.getAllWasteAreaByWarehouse(warehouseUuid));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get production area by warehouse uuid",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/productionArea"})
    @ResponseBody
    public GenericResponse getProductionAreaByWarehouseUuid(@RequestParam(name = "warehouseUuid", required = true) String warehouseUuid, HttpServletResponse response) {
        try {
            if (StringUtils.isEmpty(warehouseUuid))
                return new DataResponse(false, MESSAGE_WAREHOUSEID_NOTFOUND);
            else
                return new DataResponse(true, inventoryService.getProductionAreaByWarehouse(warehouseUuid));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of ripeness level",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/ripenessLevel"})
    @ResponseBody
    public GenericResponse getRipenessLevel(HttpServletResponse response) {
        try {
            return new DataResponse(true, inventoryService.getRipenessLevel());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of outbound type",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/outboundType"})
    @ResponseBody
    public GenericResponse getOutboundType(HttpServletResponse response) {
        try {
            return new DataResponse(true, inventoryService.getCodeDescription(Constants.CODE_DESCRIPTION_OUTBOUND));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of waste",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/waste"})
    @ResponseBody
    public GenericResponse getWaste(@RequestParam(name = "type", required = false) String type, HttpServletResponse response) {
        try {
            List<InvCodeDescription> list = invCodeDescriptionDao.findGradeWaste();
            var invCodeDescription = list.stream().filter(x -> type.equals(x.getCode())).findAny().orElse(null);
            return new DataResponse(true, invCodeDescription);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of inbound type",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/inboundType"})
    @ResponseBody
    public GenericResponse getInboundType(HttpServletResponse response) {
        try {
            return new DataResponse(true, inventoryService.getCodeDescription(Constants.CODE_DESCRIPTION_INBOUND));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get Po Code Incremental",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/poCodeIncrement"})
    @ResponseBody
    public GenericResponse getPoCodeIncremental(HttpServletResponse response) {
        try {
            return new DataResponse(true, inventoryService.getWmsPoSkuCodeIncremental());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of Sync history by warehouse from yesterday to current day",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/syncHistories"})
    @ResponseBody
    public GenericResponse getSyncHistories(@RequestParam(name = "warehouseUuid", required = false) String warehouseUuid, HttpServletResponse response) {
        try {
            return new DataResponse(true, syncService.findAllSyncHistory(warehouseUuid));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Detail of Sync history",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "historyId", description = "History ID", in = ParameterIn.QUERY, required = true)
            }
    )
    @GetMapping(value = {"/syncHistoryDetail"})
    @ResponseBody
    public GenericResponse getSyncHistoryDetail(@RequestParam(name = "historyId") Long historyId, HttpServletResponse response) {
        try {
            return new DataResponse(true, syncService.findSyncHistoryDetail(historyId));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Sync Histories",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = {"/syncAllHistories"})
    @ResponseBody
    public GenericResponse syncAllHistories(@RequestParam String warehouseUuid, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);

            return new DataResponse(true, syncService.syncAllSyncHistories(warehouseUuid, email));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Last Sync History",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/getLastHistories"})
    @ResponseBody
    public GenericResponse getLastHistoriesDate(HttpServletResponse response) {
        try {
            return new DataResponse(true, syncService.getLastSyncHistory());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "Get top 10 record sync history by warehouse ",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/syncHistoriesByWarehouse"})
    @ResponseBody
    public GenericResponse getHistoriesByWarehouse(@RequestParam(name = "warehouseUuid", required = true) String warehouseUuid, HttpServletResponse response) {
        try {
            return new DataResponse(true, syncService.getAllSyncHistoryByWarehouse(warehouseUuid));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of waste reason",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/wasteReasons"})
    @ResponseBody
    public GenericResponse getWasteReasons(HttpServletResponse response) {
        try {
            return new DataResponse(true, inventoryService.getCodeDescription(Constants.CODE_DESCRIPTION_WASTE_REASON));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of module",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/modules"})
    @ResponseBody
    public GenericResponse getModules(HttpServletResponse response) {
        try {
            return new DataResponse(true, inventoryService.getAllActiveMenus());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List of user role",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/userRoles"})
    @ResponseBody
    public GenericResponse getUserRoles(HttpServletResponse response) {
        try {
            return new DataResponse(true, inventoryService.getCodeDescription(CODE_DESCRIPTION_USER_ROLE));
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "create a new submit key",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/submitKey"})
    @ResponseBody
    public GenericResponse createSessionSubmit(HttpServletResponse response) {
        try {
            var result = inventoryService.createSessionSubmit();
            return new DataResponse(true, result);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "check a submit key",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/checkSubmitKey"})
    @ResponseBody
    public GenericResponse getSessionSubmit(@RequestParam(name = "submitKey", required = true) String submitKey, HttpServletResponse response) {
        try {
            var result = inventoryService.getSessionSubmit(submitKey);
            Map<String, Object> map = (Map<String, Object>) result;
            var isSubmitted = !Utilities.isBlank(result) && (Boolean) map.get(ISSUBMITTED);

            return new DataResponse(true, result, Utilities.isBlank(result) ? Constants.SUBMIT_KEY_NOTEXISTS : null, isSubmitted);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


}
