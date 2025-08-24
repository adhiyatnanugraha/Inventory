package com.sayurbox.backend.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.slack.api.methods.response.chat.ChatPostMessageResponse;
import com.slack.api.methods.response.files.FilesUploadResponse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SendToSlackRequest implements Serializable {
    private String errorMessage;
    private String errorStatus;
    private String payload;
    private String url;
    private String module;
    private String appVersion;
    private String errorCodeResponse;
    private ChatPostMessageResponse chatPostMessageResponse = null;
    private FilesUploadResponse filesUploadResponse = null;
}