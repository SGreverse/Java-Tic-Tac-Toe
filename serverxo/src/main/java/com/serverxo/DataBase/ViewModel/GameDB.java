package com.serverxo.DataBase.ViewModel;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.serverxo.DataBase.Model.BaseEntity;
import com.serverxo.DataBase.Model.GameList;
import com.serverxo.DataBase.Model.GameRecord;

public class GameDB extends BaseDB {

    @Override
    protected BaseDB me() {
        return this;
    }

    @Override
    protected BaseEntity newEntity() {
        return new GameRecord();
    }

    @Override
    protected BaseEntity createModel(BaseEntity entity, ResultSet resultSet) throws java.sql.SQLException {
        GameRecord game=null;
        if(entity instanceof GameRecord) {
            game=(GameRecord)entity;
            game.id=resultSet.getInt("Id");
            game.Level=resultSet.getInt("GameLevel");
            PlayerDB playerDB=new PlayerDB();
            game.Winner=playerDB.selectPlayerById(resultSet.getInt("Winner"));
            game.Loser=playerDB.selectPlayerById(resultSet.getInt("Loser"));
            game.IsTie=resultSet.getBoolean("IsTie");
        }
        return game;

    }

    public GameList selectAllGames() {
        GameList games=null;
        try {
            this.preparedStatement=connection.prepareStatement("SELECT * FROM GameTbl");
            games=new GameList(this.select());
        } catch (SQLException e) {
            System.out.println("Error selecting all games: " + e.getMessage());
        }
        return games;
    }
    public GameList selectGamesByPlayerId(int playerId) {
        GameList games=null;
        try {
            this.preparedStatement=connection.prepareStatement("SELECT * FROM GameTbl WHERE Winner=? OR Loser=?");
            this.preparedStatement.setInt(1, playerId);
            this.preparedStatement.setInt(2, playerId);
            games=new GameList(this.select());
        } catch (SQLException e) {
            System.out.println("Error selecting games by player ID: " + e.getMessage());
        }
        return games;
    }

    @Override
    public PreparedStatement createInsertSQL(BaseEntity entity) {
        PreparedStatement preparedStatement=null;
        if(entity instanceof GameRecord) {
            GameRecord game=(GameRecord)entity;
            String sql="INSERT INTO GameTbl (GameLevel, Winner, Loser) VALUES (?,-1,-1)";
            try {
                preparedStatement=connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
                preparedStatement.setInt(1, game.Level);
            } catch (SQLException e) {
                System.out.println("Error creating insert SQL for Game: " + e.getMessage());
            }
        }
        return preparedStatement;
    }

    @Override
    public PreparedStatement createUpdateSQL(BaseEntity entity) {
        PreparedStatement preparedStatement=null;
        if(entity instanceof GameRecord) {
            GameRecord gameRecord=(GameRecord)entity;
            String sql="UPDATE GameTbl SET Winner=?, Loser=?, IsTie=? WHERE Id=?";
            try {
                preparedStatement=connection.prepareStatement(sql);
                preparedStatement.setInt(1, gameRecord.Winner.id);
                preparedStatement.setInt(2, gameRecord.Loser.id);
                preparedStatement.setBoolean(3, gameRecord.IsTie);
                preparedStatement.setInt(4, gameRecord.id);
            } catch (SQLException e) {
                System.out.println("Error creating update SQL for GameRecord: " + e.getMessage());
            }
        }
        return preparedStatement;
    }

    @Override
    public PreparedStatement createDeleteSQL(BaseEntity entity) {
        PreparedStatement preparedStatement=null;
        try {
            String sql="DELETE FROM GameTbl WHERE Id=?";
            preparedStatement=connection.prepareStatement(sql);
            preparedStatement.setInt(1, entity.id);
        } catch (SQLException e) {
            System.out.println("Error creating delete SQL for GameRecord: " + e.getMessage());
        }
        return preparedStatement;
    }

}
