package com.serverxo.ServerSideNetwork;
import java.io.Serializable;


public class StatusCode implements Serializable {
    public int code;
    public  String message;
    public String JsonData;//optional payload data(parsed object) to send to client, can be null
    
    public StatusCode(int code, String message, String payload) {
        super();
        this.code = code;
        this.message = message;
        this.JsonData = payload;
    }
    public StatusCode(int code, String message) {
        super();
        this.code = code;
        this.message = message;
    }
}
