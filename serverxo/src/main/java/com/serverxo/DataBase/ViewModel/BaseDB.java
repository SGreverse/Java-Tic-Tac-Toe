package com.serverxo.DataBase.ViewModel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.serverxo.DataBase.Model.BaseEntity;

public abstract class BaseDB {
    private static String url = "jdbc:mysql://localhost:3306/tic_tac_toe_db";
    private static String user="USE YOUR MYSQL SERVER DB USERNAME";
    private static String password="USE YOUR MYSQL SERVER DB PASSWORD";

    protected  PreparedStatement preparedStatement;
    protected Connection connection;

    public BaseDB() {
        connection=getConnection();
    }

    protected static ArrayList<ChangeEntity> updated=new ArrayList<>();

    public static Connection getConnection() {
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException e) {
            System.out.println("JDBC Driver not found: " + e.getMessage());
        }
        catch (SQLException e) {
            System.out.println("Failed to connect to the database: " + e.getMessage());
        }
        return null;
    }

    protected abstract BaseDB me();
    protected abstract BaseEntity newEntity();
    protected abstract BaseEntity createModel(BaseEntity entity,ResultSet resultSet) throws SQLException;

    public abstract PreparedStatement createInsertSQL(BaseEntity entity);
    public abstract PreparedStatement createUpdateSQL(BaseEntity entity);
    public abstract PreparedStatement createDeleteSQL(BaseEntity entity);

    public void insert(BaseEntity entity){
        BaseEntity reqEntity=this.newEntity();
        BaseDB db=this.me();
        if(entity!=null && entity.getClass()==reqEntity.getClass()){
            SQLCreator sqlCreator= db::createInsertSQL;
            ChangeEntity changeEntity=new ChangeEntity(sqlCreator, entity, true);
            updated.add(changeEntity);
        }
    }
    public void update(BaseEntity entity){
        BaseEntity reqEntity=this.newEntity();
        BaseDB db=this.me();
        if(entity!=null && entity.getClass()==reqEntity.getClass()){
            SQLCreator sqlCreator= db::createUpdateSQL;
            ChangeEntity changeEntity=new ChangeEntity(sqlCreator, entity, false);
            updated.add(changeEntity);
        }
    }
    public void delete(BaseEntity entity){
        BaseEntity reqEntity=this.newEntity();
        BaseDB db=this.me();
        if(entity!=null && entity.getClass()==reqEntity.getClass()){
            SQLCreator sqlCreator= db::createDeleteSQL;
            ChangeEntity changeEntity=new ChangeEntity(sqlCreator, entity, false);
            updated.add(changeEntity);
        }
    }





    public ArrayList<BaseEntity> select() {
        BaseEntity entity;
        ArrayList<BaseEntity> list = new ArrayList<>();
        ResultSet resultSet=null;
        try {
            resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                entity=newEntity();
                createModel(entity, resultSet);
                list.add(entity);
            }
        } 
        catch (SQLException e) {
            System.out.println("Error executing select query: " + e.getMessage());
        }
        finally {
            try{
                if (resultSet != null && !resultSet.isClosed()) {resultSet.close();}
                if(preparedStatement!=null && !preparedStatement.isClosed()) {preparedStatement.close();}
            } catch (SQLException e) {System.out.println("Error closing resources: " + e.getMessage());}
        }
        return list;
    }

    public static int saveChanges() {
        int count=0;
        PreparedStatement preparedStatement=null;
        Connection connection=getConnection();
        try {
            connection.setAutoCommit(false);
            for(ChangeEntity item:updated){
                preparedStatement=item.getSqlCreator().CreateSql(item.getEntity());
                count+=preparedStatement.executeUpdate();

                if(item.isNew()){
                    ResultSet rs = preparedStatement.getGeneratedKeys();
                    if(rs.next()){
                        item.getEntity().id=rs.getInt(1);
                    }
                    rs.close();
                }
            }
            connection.commit();
        } 
        catch (SQLException e) {
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException ex) {
                System.out.println("Error rolling back transaction: " + ex.getMessage());
            }
            System.out.println("Transaction rolled back due to an error: " + e.getMessage());
        } 
        finally {
            updated.clear();
            try{
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {System.out.println("Error closing connection: " + e.getMessage());}
            try{
                if (preparedStatement != null && !preparedStatement.isClosed()) {preparedStatement.close();}
            } catch (SQLException e) {System.out.println("Error closing PreparedStatement: " + e.getMessage());}
        }
        return count;
    }

}
