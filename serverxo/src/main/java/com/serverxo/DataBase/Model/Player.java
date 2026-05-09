package com.serverxo.DataBase.Model;

public class Player extends BaseEntity {
    public String Username;
    
    public String getUsername() {
        return Username;
    }

    public void setUsername(String username) {
        this.Username = username;
    }
}
