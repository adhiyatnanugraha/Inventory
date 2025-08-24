package com.sayurbox.backend.exceptions;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseException extends RuntimeException {

    private static final long serialVersionUID = -4686695722125842437L;

    private String status;

    private String message;

    private String code;

    private Integer httpStatusCode;

    @Override
    public String toString() {
        var sb = new StringBuilder(" | Exception : " + getClass());
        if(getCause() != null)
            sb.append(" | Cause : " + getCause());
        if(getMessage() != null)
            sb.append(" | Exception message : " + getMessage().replace("\"", ""));
		
		  if(getStatus() != null) sb.append(" | Status : " + getStatus());
		  sb.append(" | error : " + this.getCode());
		 
        if(getStackTrace() != null)
            sb.append(" | StackTrace : " + StringUtils.join(
                    Arrays.asList(getStackTrace()).subList(0, Math.min(getStackTrace().length,15)),
                    "____"));
        return sb.toString();
    }

}
