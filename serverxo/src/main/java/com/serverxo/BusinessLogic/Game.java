package com.serverxo.BusinessLogic;

import com.serverxo.DataBase.Model.BaseEntity;
import com.serverxo.DataBase.Model.GameRecord;
import com.serverxo.DataBase.Model.Player;
import com.serverxo.DataBase.ViewModel.BaseDB;
import com.serverxo.DataBase.ViewModel.GameDB;

import javafx.util.Pair;

public class Game extends  BaseEntity  {

    XOBoard gameBoard;
    public int[] players;
    public int currentPlayer;
    public int level;
    private Pair<Integer, Integer> lastMove;

    public int winnerid=-1;

    GameState gameState=GameState.RUNNING;
    public Game() {}
    public Game(int player1,int player2, int level) {
        super();
        this.gameBoard=new XOBoard(level);
        this.players=new int[]{player1,player2};
        this.currentPlayer=0;
        this.level=level;
        this.lastMove=new Pair<>(-1, -1);
    }
    private void next(){
        this.currentPlayer=(this.currentPlayer+1)%2;
    }

    public Move getCurrentMove(){
        return new Move(this.players[this.currentPlayer], this.id, this.lastMove.getKey(), this.lastMove.getValue());
    }
    public void setSquare(int row,int col){
        this.lastMove=new Pair<>(row, col);
        if(currentPlayer==0){
            this.gameBoard.setSquare(row, col, 'X');
        }
        else{
            this.gameBoard.setSquare(row, col, 'O');
        }
        if(this.gameBoard.checkWin(row, col, currentPlayer==0?"X":"O")){
            this.gameState=GameState.ENDED;
            this.winnerid=this.players[this.currentPlayer];
            UpdateDataBase(this.players[this.currentPlayer], this.players[(this.currentPlayer+1)%2]);

        }
        else if(this.gameBoard.isFull()){
            this.gameState=GameState.TIE;
            UpdateDataBase(this.players[0], this.players[1]);
        }
        else{
            next();
        }
    }
    public void PlayerQuit(int playerId){
        this.gameState=GameState.ENDED;
        if(this.players[0]==playerId){
            winnerid=this.players[1];
            UpdateDataBase(this.players[1], this.players[0]);
        }
        else{
            winnerid=this.players[0];
            UpdateDataBase(this.players[0], this.players[1]);
        }
    }
    public void UpdateDataBase(int winnerId, int loserId){
        GameDB gameDB=new GameDB();
        GameRecord gameRecord=new GameRecord();
        gameRecord.id=this.id;
        gameRecord.Winner=new Player();
        gameRecord.Winner.id=winnerId;
        gameRecord.Loser=new Player();
        gameRecord.Loser.id=loserId;
        gameRecord.Level=this.level;
        gameRecord.IsTie=this.gameState==GameState.TIE;
        gameDB.update(gameRecord);
        BaseDB.saveChanges();
    }
}