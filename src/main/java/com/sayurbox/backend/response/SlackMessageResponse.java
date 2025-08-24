package com.sayurbox.backend.response;

import java.io.Serializable;

public class SlackMessageResponse implements Serializable {
    String botId;
    String type;
    String text;
    String user;
    String ts;
    String team;
    SlackBotProfileResponse botProfile;
}