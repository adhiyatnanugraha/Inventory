package com.sayurbox.backend.controller;

import com.sayurbox.backend.request.SendToSlackRequest;
import com.sayurbox.backend.response.DataResponse;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.response.SendToSlackResponse;
import com.sayurbox.backend.service.SlackService;
import com.sayurbox.backend.util.Utilities;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import org.apache.logging.log4j.ThreadContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

import static com.sayurbox.backend.util.Constants.*;

@RestController
@RequestMapping(SLACK_CONTROLLER_URL)
public class SlackController {
    private static final Logger LOGGER = LoggerFactory.getLogger(SlackController.class);

    @Autowired
    private SlackService slackService;

    @Operation(
            summary = "Send To Slack Request",
            parameters = {
                    @Parameter(name = SESSION_ID, description = "User Session ID", in = ParameterIn.HEADER, required = true)
            }
    )
    @PostMapping(value = {"/sendToSlack"})
    public GenericResponse sendToSlack(@RequestBody SendToSlackRequest sendToSlackRequest, HttpServletResponse response) {
        try {
            var email = ThreadContext.get(USER_EMAIL);

            SendToSlackResponse slackResponse = slackService.sendToSlack(sendToSlackRequest, email);
            StringBuilder message = new StringBuilder();
            if (Boolean.TRUE.equals(slackResponse.getIsSuccess())) {
                message = new StringBuilder("Send To Slack Success");
            } else {
                for (String messageErrors : slackResponse.getSendToSlackRequest().getChatPostMessageResponse().getErrors()) {
                    message.append(messageErrors).append(", ");
                }
            }
            return new DataResponse(slackResponse.getIsSuccess(), slackResponse, message.toString());
        } catch (Exception e) {
            return Utilities.errorResponse(e, response, LOGGER);
        }
    }
}
