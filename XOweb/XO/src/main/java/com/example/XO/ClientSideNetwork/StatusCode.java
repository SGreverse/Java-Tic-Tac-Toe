package com.example.XO.ClientSideNetwork;
import java.io.Serializable;


public class StatusCode implements Serializable {
    public int code;
    public  String message;

    public String JsonData;
    public StatusCode(int code, String message, Object data) {
        super();
        this.code = code;
        this.message = message;
        this.JsonData = new com.google.gson.Gson().toJson(data);
    }
    public StatusCode(int code, String message) {
        super();
        this.code = code;
        this.message = message;
    }
}
