package com.sayurbox.backend.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@EqualsAndHashCode(callSuper = true)
public class SearchRequest extends BaseRequest {

    private Integer page;

    private Integer limit;

    private Map<String, Object> filter;

    //@EnumClassValidator(enumClass = SearchType.class, message = "Invalid searchType")
    private String searchType;

}
