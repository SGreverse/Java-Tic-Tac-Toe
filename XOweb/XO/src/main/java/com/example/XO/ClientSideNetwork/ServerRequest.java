package com.example.XO.ClientSideNetwork;

import java.io.Serializable;

public class ServerRequest implements Serializable {
    public String ActionType;
    public String JsonData;

    public ServerRequest(String actionType, Object data) {
        super();
        this.ActionType = actionType;
        this.JsonData = NetworkJsonParser.ParseDataTOJson(data);
    }
    public ServerRequest(String actionType) {
        super();
        this.ActionType = actionType;
    }
}
