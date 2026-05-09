package com.serverxo.BusinessLogic;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.serverxo.DataBase.Model.GameRecord;
import com.serverxo.DataBase.Model.Player;
import com.serverxo.DataBase.ViewModel.BaseDB;
import com.serverxo.DataBase.ViewModel.GameDB;
import com.serverxo.DataBase.ViewModel.PlayerDB;
import com.serverxo.ServerSideNetwork.JoinGameRequest;
import com.serverxo.ServerSideNetwork.NetworkJsonParser;
import com.serverxo.ServerSideNetwork.ServerRequest;
import com.serverxo.ServerSideNetwork.StatusCode;


public class BusinessInterface {
    static Map<Integer, Game> gamelist = new HashMap<>();
    static Map<Level, Integer> playerqueue = new HashMap<Level, Integer>(){
        {
            put(Level.EASY, -1);
            put(Level.MEDIUM, -1);
            put(Level.HARD, -1);
        }
    };

    public static StatusCode decideAction(ServerRequest request) {
        BusinessLogicFunc action;
        switch (request.ActionType) {
            case "Login":
                action = BusinessInterface::Login;
                break;
            case "JoinGameQueue":
                action = BusinessInterface::addPlayer;
                break;
            case "IsInGame":
                action = BusinessInterface::isInGame;
                break;
            case "GetCurrentMove":
                action = BusinessInterface::getCurrentMove;
                break;
            case "MakeMove":
                action = BusinessInterface::makeMove;
                break;
            case "GetAllGamesOfUser":
                action = BusinessInterface::GetAllGameByUser;
                break;
            case "UpdatePlayer":
                action = BusinessInterface::UpdatePlayer;
                break;
            default:
                return new StatusCode(400, "Invalid Action Type");
        }

        return action.Perform(request);
    }
    public static StatusCode Login(ServerRequest request) {
        String username=NetworkJsonParser.ParseJsonToData(request.JsonData, String.class);
        PlayerDB playerDB = new PlayerDB();
        Player player = playerDB.selectPlayerByUsername(username);
        if (player == null) {
            return new StatusCode(404, "Player not found");
        }
        return new StatusCode(200, "Login successful", NetworkJsonParser.ParseDataTOJson(player));
    }

    public static StatusCode addPlayer(ServerRequest request) {
        JoinGameRequest joinRequest = NetworkJsonParser.ParseJsonToData(request.JsonData, JoinGameRequest.class);

        int UserId=joinRequest.playerId;
        Level level=joinRequest.level;

        if (playerqueue.containsValue(UserId)) {
            return new StatusCode(400, "Player already in queue");
        }   
        if (playerqueue.get(level) != -1) {
            int otherPlayerId = playerqueue.get(level);
            Game newgame = new Game(UserId, otherPlayerId, level.getSize());
            GameDB gameDB = new GameDB();
            GameRecord newgameRecord = new GameRecord();      
            newgameRecord.Level = level.getSize();
            gameDB.insert(newgameRecord);
            BaseDB.saveChanges();
            newgame.id = newgameRecord.id;
            gamelist.put(UserId, newgame);
            gamelist.put(otherPlayerId, newgame);

            playerqueue.put(level, -1);
        } else {
            playerqueue.put(level, UserId);
        }
        return new StatusCode(200, "Player added to queue");
        
    } 

    public static StatusCode isInGame(ServerRequest request) {
        int UserId=NetworkJsonParser.ParseJsonToData(request.JsonData, Integer.class);
        if (gamelist.containsKey(UserId)) {
            return new StatusCode(200, "User is in game", NetworkJsonParser.ParseDataTOJson((gamelist.get(UserId).getCurrentMove())));
        } else {
            return new StatusCode(404, "User is not in game");
        }
    }

    public static StatusCode getCurrentMove(ServerRequest request){
        int UserId=NetworkJsonParser.ParseJsonToData(request.JsonData, Move.class).PlayerId;
        if(gamelist.containsKey(UserId) && (gamelist.get(UserId).gameState==GameState.ENDED || gamelist.get(UserId).gameState==GameState.TIE)){
            Game endedGame=gamelist.get(UserId);

            String payload=NetworkJsonParser.CreateJsonField( "winner", endedGame.winnerid);
            payload=NetworkJsonParser.AddFieldToJson(payload, "gameState", endedGame.gameState);
            payload=NetworkJsonParser.AddFieldToJson(payload, "lastmove", endedGame.getCurrentMove());

            gamelist.remove(UserId);
            return new StatusCode(201,"Game Already Ended",payload);
        }
        return new StatusCode(200,"Success",NetworkJsonParser.ParseDataTOJson(gamelist.get(UserId).getCurrentMove()));
    }

    public static StatusCode makeMove(ServerRequest request){
        Move move = NetworkJsonParser.ParseJsonToData(request.JsonData, Move.class);
        int UserId=move.PlayerId;
        int row=move.Row;
        int col=move.Col;
        if(!gamelist.containsKey(UserId)){
            return new StatusCode(404,"User is not in game");
        }
        Game currentGame=gamelist.get(UserId);
        if(!currentGame.gameBoard.isLegalMove(row, col)){
            return new StatusCode(400,"Illegal Move");
        }
        currentGame.setSquare(row, col);
        return new StatusCode(200,"Success");
    }

    public static StatusCode GetAllGameByUser(ServerRequest request){
        int UserId=NetworkJsonParser.ParseJsonToData(request.JsonData, Integer.class);
        GameDB gameDB = new GameDB();
        List<GameRecord> games = gameDB.selectGamesByPlayerId(UserId);
        return new StatusCode(200,"Success",NetworkJsonParser.ParseDataTOJson(games));
    }

    public static StatusCode UpdatePlayer(ServerRequest request){
        Player player = NetworkJsonParser.ParseJsonToData(request.JsonData, Player.class);
        PlayerDB playerDB = new PlayerDB();
        playerDB.update(player);
        int records=BaseDB.saveChanges();
        if(records==0){
            return new StatusCode(500,"failed to update player");
        }
        return new StatusCode(200,"Player Updated Successfully");
    }

    public static void PlayerQuit(int playerId){
        if(gamelist.containsKey(playerId)){
            Game currentGame=gamelist.get(playerId);
            currentGame.PlayerQuit(playerId);
        }
        if(playerqueue.containsValue(playerId)){
            Level levelToRemove = null;
            for (Level level : playerqueue.keySet()) {
                if (playerqueue.get(level) == playerId) {
                    levelToRemove = level;
                    break;
                }
            }
            if (levelToRemove != null) {
                playerqueue.put(levelToRemove, -1);
            }
        }
    }
}
