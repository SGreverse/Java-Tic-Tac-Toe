package com.serverxo.ServerSideNetwork;

import com.serverxo.BusinessLogic.Level;

public class JoinGameRequest {
    public int playerId;
    public Level level;

    public JoinGameRequest(int playerId, Level level) {
        this.playerId = playerId;
        this.level = level;
    }
    
    public JoinGameRequest() {}
}
