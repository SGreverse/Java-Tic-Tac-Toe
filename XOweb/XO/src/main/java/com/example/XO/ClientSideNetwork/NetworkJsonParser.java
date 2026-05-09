package com.example.XO.ClientSideNetwork;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class NetworkJsonParser {
    public static <T> String ParseDataTOJson(T data){ 
        String Jsondata= new Gson().toJson(data);
        return Jsondata;
    }
    public static <T> T ParseJsonToData(String json, Class<T> cls){ 
        T data= new Gson().fromJson(json, cls);
        return data;
    }
    
    public static <T> T ParseOneFieldFromJson(String json, String fieldName, Class<T> cls){ 
        return new Gson().fromJson(JsonParser.parseString(json).getAsJsonObject().get(fieldName), cls);
    }
    public static String CreateJsonField(String fieldName, Object fieldValue){ 
        JsonObject jsonObject = new JsonObject();
        jsonObject.add(fieldName, new Gson().toJsonTree(fieldValue));
        return jsonObject.toString();
    }
    public static String AddFieldToJson(String json, String fieldName, Object fieldValue){ 
        JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();
        jsonObject.add(fieldName, new Gson().toJsonTree(fieldValue));
        return jsonObject.toString();
    }
}
