package com.serverxo;

import java.io.IOException;

import com.serverxo.DataBase.Model.GameRecord;
import com.serverxo.DataBase.Model.Player;
import com.serverxo.DataBase.ViewModel.BaseDB;
import com.serverxo.DataBase.ViewModel.GameDB;
import com.serverxo.DataBase.ViewModel.PlayerDB;
import com.serverxo.ServerSideNetwork.Server;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PrimaryController {

    private Server hostserver;

    private ObservableList<Player> players;

    @FXML private TableView<Player> playerTable;
    
    @FXML private VBox playerView;
    @FXML private VBox historyView;
    @FXML private Label historyTitleLabel;
    @FXML private TableView<GameRecord> historyTable; 

    @FXML
    public void initialize() {
        try {
            System.out.println("Starting Server...");
            this.hostserver = new Server();
            Thread serverThread = new Thread(() -> this.hostserver.WaitForConnections());
            serverThread.start();
            System.out.println("Server Started Successfully.");
        } catch (IOException e) {
            System.out.println("Could not start server:");
        }
        PlayerDB playerDB=new PlayerDB();
        players=FXCollections.observableArrayList(playerDB.selectAllPlayers());
        playerTable.setItems(players);
    }
    @FXML
    private void Refresh(){
        PlayerDB playerDB=new PlayerDB();
        players=FXCollections.observableArrayList(playerDB.selectAllPlayers());
        playerTable.setItems(players);
    }
    @FXML
    private void handleDeletePlayer(){
        Player selectedPlayer = playerTable.getSelectionModel().getSelectedItem();
        if (selectedPlayer != null) {
            PlayerDB playerDB = new PlayerDB();
            playerDB.delete(selectedPlayer);
            int savenumber=BaseDB.saveChanges();
            if(savenumber>0){
                players.remove(selectedPlayer);
            }
            
        }
    }

    @FXML
    private void handleEditPlayer() {
        Player selectedPlayer = playerTable.getSelectionModel().getSelectedItem();
        if (selectedPlayer != null) {
            boolean saved = showPlayerEditDialog(selectedPlayer);
            if (saved) {
                PlayerDB playerDB = new PlayerDB();
                playerDB.update(selectedPlayer);
                BaseDB.saveChanges();
            }
        }
    }
    @FXML
    private void handleAddPlayer() {
        Player newPlayer = new Player();
        
        boolean saved = showPlayerEditDialog(newPlayer);
        if (saved) {
            PlayerDB playerDB = new PlayerDB();
            playerDB.insert(newPlayer);
            int savenumber=BaseDB.saveChanges();
            if(savenumber>0){
                players.add(newPlayer);
            } 
        }
    }
     @FXML
    private void handleShowHistory() {
        Player selectedPlayer = playerTable.getSelectionModel().getSelectedItem();
        
        if (selectedPlayer != null) {
            historyTitleLabel.setText("History: " + selectedPlayer.getUsername());
            
            System.out.println("Loading history for player ID: " + selectedPlayer.getId());
            GameDB gameDB = new GameDB();
            ObservableList<GameRecord> observableGameList = FXCollections.observableArrayList(gameDB.selectGamesByPlayerId(selectedPlayer.getId()));

            historyTable.setItems(observableGameList);

            playerView.setVisible(false);
            historyView.setVisible(true);
        }
    }

    @FXML
    private void handleBackToPlayers() {
        historyView.setVisible(false);
        playerView.setVisible(true);
    }

    public boolean showPlayerEditDialog(Player player) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("player_dialog.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Edit Player");
            dialogStage.initModality(Modality.WINDOW_MODAL); 
            dialogStage.initOwner(playerTable.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            PlayerDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setPlayer(player); 

            dialogStage.showAndWait();

            return controller.isSaveClicked();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
