package com.serverxo.DataBase.ViewModel;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.serverxo.DataBase.Model.BaseEntity;
import com.serverxo.DataBase.Model.Player;
import com.serverxo.DataBase.Model.PlayerList;

public class PlayerDB extends BaseDB {

    @Override
    protected BaseDB me() {
        return this;
    }
    
    @Override
    protected BaseEntity newEntity() {
        return new Player();
    }

    @Override
    protected BaseEntity createModel(BaseEntity entity,ResultSet resultSet) throws SQLException {
        Player player=null;
        if(entity instanceof Player) {
            player=(Player)entity;
            player.id=resultSet.getInt("Id");
            player.Username=resultSet.getString("Username");
        }
        return player;
    }

    public PlayerList selectAllPlayers() {
        PlayerList players=null;
        try {
            this.preparedStatement=connection.prepareStatement("SELECT * FROM PlayerTbl");
            players=new PlayerList(this.select());
        } catch (SQLException e) {
            System.out.println("Error selecting all players: " + e.getMessage());
        }
        return players;
    }
    public Player selectPlayerById(int id) {
        PlayerList players=null;
        try {
            this.preparedStatement=connection.prepareStatement("SELECT * FROM PlayerTbl WHERE Id=?");
            this.preparedStatement.setInt(1, id);
            players=new PlayerList(this.select());
            return !players.isEmpty() ? players.get(0) : null;
        } catch (SQLException e) {
            System.out.println("Error selecting player by ID: " + e.getMessage());
        }
        return null;
    }
    public Player selectPlayerByUsername(String username) {
        PlayerList players=null;
        try {
            this.preparedStatement=connection.prepareStatement("SELECT * FROM PlayerTbl WHERE Username=?");
            this.preparedStatement.setString(1, username);
            players=new PlayerList(this.select());
            return !players.isEmpty() ? players.get(0) : null;
        } catch (SQLException e) {
            System.out.println("Error selecting player by username: " + e.getMessage());
        }
        return null;
    }
    
    @Override
    public PreparedStatement createInsertSQL(BaseEntity entity) {
        PreparedStatement preparedStatement=null;
        if(entity instanceof Player) {
            Player player=(Player)entity;
            String sql="INSERT INTO PlayerTbl (Username) VALUES (?)";
            try {
                preparedStatement=connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
                preparedStatement.setString(1, player.Username);
            } catch (SQLException e) {
                System.out.println("Error creating insert SQL for Player: " + e.getMessage());
            }
        }
        return preparedStatement;
    }

    @Override
    public PreparedStatement createDeleteSQL(BaseEntity entity) {
        PreparedStatement preparedStatement=null;
        String sql="DELETE FROM PlayerTbl WHERE Id=?";
        try {
            preparedStatement=connection.prepareStatement(sql);
            preparedStatement.setInt(1, entity.id);
        } catch (SQLException e) {
            System.out.println("Error creating delete SQL for Player: " + e.getMessage());
        }
        return preparedStatement;
    }

    @Override
    public PreparedStatement createUpdateSQL(BaseEntity entity) {
        PreparedStatement preparedStatement=null;
        if(entity instanceof Player) {
            Player player=(Player)entity;
            String sql="UPDATE PlayerTbl SET Username=? WHERE Id=?";
            try {
                preparedStatement=connection.prepareStatement(sql);
                preparedStatement.setString(1, player.Username);
                preparedStatement.setInt(2, player.id);
            } catch (SQLException e) {
                System.out.println("Error creating update SQL for Player: " + e.getMessage());
            }
        }
        return preparedStatement;
    }


    
    

}
