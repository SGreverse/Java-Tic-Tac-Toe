package com.serverxo.DataBase.Model;

public class GameRecord extends BaseEntity {
    public Player Winner;
    public Player Loser;
    public int Level;
    public boolean IsTie;

    public String getPlayer1Name() {
        return (Winner != null) ? Winner.getUsername() : "Unknown";
    }

    public String getPlayer2Name() {
        return (Loser != null) ? Loser.getUsername() : "Unknown";
    }
    
    public String getResult() {
        if (IsTie) {
            return "DRAW"; 
        }
        return "WINNER: " + getPlayer1Name();
    }
}
