package com.sayurbox.backend.service;

import com.sayurbox.backend.controller.SlackController;
import com.sayurbox.backend.request.SendToSlackRequest;
import com.sayurbox.backend.response.SendToSlackResponse;
import com.slack.api.Slack;
import com.slack.api.methods.response.chat.ChatPostMessageResponse;
import com.slack.api.methods.response.files.FilesUploadResponse;
import com.slack.api.model.block.composition.OptionObject;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import static com.slack.api.model.block.Blocks.*;
import static com.slack.api.model.block.composition.BlockCompositions.markdownText;
import static com.slack.api.model.block.composition.BlockCompositions.plainText;
import static com.slack.api.model.block.element.BlockElements.*;

@Service
@Slf4j
public class SlackService extends BaseService {
    private static final Logger LOGGER = LoggerFactory.getLogger(SlackController.class);
    public SendToSlackResponse sendToSlack(SendToSlackRequest sendToSlackRequest, String email) {
        try (Slack slack = new Slack()) {
            DateTime dt = new DateTime();
            DateTimeFormatter dateFormat = DateTimeFormat.forPattern("ddmmyy");
            DateTimeFormatter timeFormat = DateTimeFormat.forPattern("HHmmss");
            String date = dateFormat.print(dt);
            String time = timeFormat.print(dt);

            OptionObject optionObjectCheckbox = new OptionObject();
            optionObjectCheckbox.setValue("Verify");
            optionObjectCheckbox.setText(plainText(pt -> pt.emoji(true).text("Verify")));
            List<OptionObject> optionCheckboxes = new ArrayList<>();
            optionCheckboxes.add(optionObjectCheckbox);

            OptionObject optionErrorStatusOpen = new OptionObject();
            optionErrorStatusOpen.setValue("Open");
            optionErrorStatusOpen.setText(plainText(pt -> pt.emoji(true).text("Open")));

            OptionObject optionErrorStatusInProgress = new OptionObject();
            optionErrorStatusInProgress.setValue("In Progress");
            optionErrorStatusInProgress.setText(plainText(pt -> pt.emoji(true).text("In Progress")));

            OptionObject optionErrorStatusClosed = new OptionObject();
            optionErrorStatusClosed.setValue("Closed");
            optionErrorStatusClosed.setText(plainText(pt -> pt.emoji(true).text("Closed")));

            List<OptionObject> optionErrorStatuses = new ArrayList<>();
            optionErrorStatuses.add(optionObjectCheckbox);
            optionErrorStatuses.add(optionErrorStatusInProgress);
            optionErrorStatuses.add(optionErrorStatusClosed);

            List<String> slackChannelIds = new ArrayList<>();
            slackChannelIds.add(slackChannelId);

            var messageId = ":bee: Error raised! " + date + "a" + time;

            ChatPostMessageResponse response = slack.methods(slackBotToken).chatPostMessage(req -> req
                    .channel(slackChannelId)
                    .blocks(asBlocks(
                            section(section -> section.text(markdownText(messageId))),
                            divider(),
                            section(section -> section.text(markdownText(email + " has raised this error: "))),
                            section(section -> section.text(markdownText("Message : " + sendToSlackRequest.getErrorMessage()))),
                            section(section -> section.text(markdownText("Code Response : " + sendToSlackRequest.getErrorCodeResponse()))),
                            section(section -> section.text(markdownText("Module : " + sendToSlackRequest.getModule()))),
                            section(section -> section.text(markdownText("Version : " + sendToSlackRequest.getAppVersion()))),
                            divider(),
                            section(section -> section.text(markdownText("Verify this error :\n"))),
                            actions(actions -> actions
                                    .elements(asElements(
                                            checkboxes(c -> c.options(optionCheckboxes))
                                    ))
                            ),
                            section(section -> section.text(markdownText("Assign to :"))),
                            actions(actions -> actions
                                    .elements(asElements(
                                            usersSelect(uS -> uS.placeholder(plainText(pt -> pt.emoji(true).text("Select User to Assign"))))
                                    ))
                            ),
                            section(section -> section.text(markdownText("Status Error :"))),
                            actions(actions -> actions
                                    .elements(asElements(
                                            staticSelect(sS -> sS.options(optionErrorStatuses).actionId("static_select").placeholder(plainText(pt -> pt.emoji(true).text("Select Error Status"))))
                                    ))
                            )
                    ))
            );

            sendToSlackRequest.setChatPostMessageResponse(response);

            if(sendToSlackRequest.getPayload() != null && !sendToSlackRequest.getPayload().isEmpty()) {
                FilesUploadResponse response2 = slack.methods(slackBotToken)
                        .filesUpload(req -> req.channels(slackChannelIds)
                                .content(sendToSlackRequest.getPayload())
                                .initialComment("File Payload For " + date + "a" + time)
                                .title("File Payload For " + date + "a" + time)
                                .filetype("txt"));

                sendToSlackRequest.setFilesUploadResponse(response2);

                LOGGER.info("Payload {} : {}", messageId, sendToSlackRequest.getPayload());
            }

            return new SendToSlackResponse(response.isOk(), sendToSlackRequest, email, "");
        } catch (Exception slackApiException) {
            return new SendToSlackResponse(false, null, email, slackApiException.getMessage());
        }
    }
}
