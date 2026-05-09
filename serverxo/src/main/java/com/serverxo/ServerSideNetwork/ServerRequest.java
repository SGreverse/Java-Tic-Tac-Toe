package com.serverxo.ServerSideNetwork;

import java.io.Serializable;

public class ServerRequest implements Serializable {
    public String ActionType;
    public String JsonData;

    public ServerRequest(String actionType, Object data) {
        super();
        this.ActionType = actionType;
        this.JsonData = NetworkJsonParser.ParseDataTOJson(data);
    }
}

