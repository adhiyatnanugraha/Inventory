package com.sayurbox.backend.response;

import java.io.Serializable;

public class SlackBotProfileResponse implements Serializable {
    String id;
    Boolean deleted;
    String name;
    String updated;
    String appId;
    String teamId;
}