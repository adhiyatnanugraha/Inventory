package com.sayurbox.backend.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class WmsResponse implements Serializable {
	
	private static final Long serialVersionUID = -5476365207798154437L;

	private Boolean isSuccess;
	
	private String message;
	
	private String pages;
	
    private String elements;

    private String uuid;
    
    public WmsResponse(Boolean isSuccess, String message) {
    	this.isSuccess = isSuccess;
    	this.message = message;
    }

	public WmsResponse(Boolean isSuccess, String message, String uuid) {
		this.isSuccess = isSuccess;
		this.message = message;
		this.uuid = uuid;
	}
	
}
