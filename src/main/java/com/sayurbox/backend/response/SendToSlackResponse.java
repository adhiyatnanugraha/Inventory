package com.sayurbox.backend.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.sayurbox.backend.request.SendToSlackRequest;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@EqualsAndHashCode(callSuper = true)
public class SendToSlackResponse extends DataResponse {
    private Boolean isSuccess = Boolean.TRUE;
    private SendToSlackRequest sendToSlackRequest;
    private String email;
    private String errorMessage;
    private Boolean isSubmitted = null;

    public SendToSlackResponse(Boolean isSuccess,SendToSlackRequest sendToSlackRequest,String email,String errorMessage){
        this.isSuccess = isSuccess;
        this.sendToSlackRequest = sendToSlackRequest;
        this.email = email;
        this.errorMessage = errorMessage;
    }

}