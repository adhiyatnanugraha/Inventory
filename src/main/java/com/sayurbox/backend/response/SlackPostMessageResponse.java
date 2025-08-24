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
public class SlackPostMessageResponse implements Serializable {
    private static final Long serialVersionUID = 8718039374744745563L;
    private Boolean ok;
    private String channel;
    private String ts;
    private String warning;
    private SlackMessageResponse slackMessageResponse;
}