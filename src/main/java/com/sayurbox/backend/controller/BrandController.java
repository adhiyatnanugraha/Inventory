package com.sayurbox.backend.controller;

import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.service.BrandTypeService;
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
@RequestMapping("/brand")
public class BrandController {
    private static final Logger LOGGER = LoggerFactory.getLogger(BrandController.class);

    @Autowired
    private BrandTypeService brandTypeService;



    @Operation(
            summary = "List all brand",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value = {"/"})
    @ResponseBody
    public GenericResponse getAllBrand(HttpServletResponse response) {
        try {
            var result = brandTypeService.getAllBrandName();

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new GenericResponse(false,HttpStatus.NOT_FOUND.name());
            }

            return new DataResponse(true, result);
        } catch (Exception e) {

            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List all brand type by brand code ",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "brandCode", description = "brand code", in = ParameterIn.PATH, required = true)
            }
    )
    @GetMapping(value = {"/{brandCode}/type"})
    @ResponseBody
    public GenericResponse getAllBrand(@PathVariable(name = "brandCode") String brandCode, HttpServletResponse response) {
        try {

            if(Utilities.isBlank(brandCode)) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new GenericResponse(false,HttpStatus.BAD_REQUEST.name() + " : "+ "brandCode required");
            }

            var result = brandTypeService.getAllContainerBrandType(brandCode);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new GenericResponse(false,HttpStatus.NOT_FOUND.name());
            }

            return new DataResponse(true, result);
        } catch (Exception e) {

            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


    @Operation(
            summary = "List all brand color by brand code and type code ",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "brandCode", description = "brand code", in = ParameterIn.PATH, required = true),
                    @Parameter(name = "typeCode", description = "type code", in = ParameterIn.PATH, required = true),
            }
    )
    @GetMapping(value = {"/{brandCode}/type/{typeCode}/color"})
    @ResponseBody
    public GenericResponse getAllBrand(@PathVariable(name = "brandCode") String brandCode,@PathVariable(name = "typeCode") String typeCode, HttpServletResponse response) {
        try {

            if(Utilities.isBlank(brandCode)) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new GenericResponse(false,HttpStatus.BAD_REQUEST.name() + " : "+ "brandCode required");
            }

            if(Utilities.isBlank(typeCode)) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new GenericResponse(false,HttpStatus.BAD_REQUEST.name() + " : "+ "typeCode required");
            }

            var result = brandTypeService.getAllBrandColor(brandCode,typeCode);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new GenericResponse(false,HttpStatus.NOT_FOUND.name());
            }

            return new DataResponse(true, result);
        } catch (Exception e) {

            return Utilities.errorResponse(e, response, LOGGER);
        }
    }

    @Operation(
            summary = "List all brand size by brand code, type code, and color",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true),
                    @Parameter(name = "brandCode", description = "brand code", in = ParameterIn.PATH, required = true),
                    @Parameter(name = "typeCode", description = "type code", in = ParameterIn.PATH, required = true),
                    @Parameter(name = "colorCode", description = "color code", in = ParameterIn.PATH, required = true),
            }
    )
    @GetMapping(value = {"/{brandCode}/type/{typeCode}/color/{colorCode}/size"})
    @ResponseBody
    public GenericResponse getAllBrand(@PathVariable(name = "brandCode") String brandCode,@PathVariable(name = "typeCode") String typeCode,
                                       @PathVariable(name = "colorCode") String colorCode,HttpServletResponse response) {
        try {

            if(Utilities.isBlank(brandCode)) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new GenericResponse(false,HttpStatus.BAD_REQUEST.name() + " : "+ "brandCode required");
            }

            if(Utilities.isBlank(typeCode)) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new GenericResponse(false,HttpStatus.BAD_REQUEST.name() + " : "+ "typeCode required");
            }

            if(Utilities.isBlank(colorCode)) {
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                return new GenericResponse(false,HttpStatus.BAD_REQUEST.name() + " : "+ "colorCode required");
            }

            var result = brandTypeService.getAllBrandSize(brandCode,typeCode,colorCode);

            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new GenericResponse(false,HttpStatus.NOT_FOUND.name());
            }

            return new DataResponse(true, result);
        } catch (Exception e) {

            return Utilities.errorResponse(e, response, LOGGER);
        }
    }


    @Operation(
            summary = "List all Pallet Type",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @GetMapping(value =  "/pallet/type")
    @ResponseBody
    public GenericResponse getAllPalletType(HttpServletResponse response) {
        try {
            var result = brandTypeService.getAllPalletBrandType();
            if(Utilities.isBlank(result)) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                return new GenericResponse(false,HttpStatus.NOT_FOUND.name());
            }
            return new DataResponse(true, result);
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }
}
