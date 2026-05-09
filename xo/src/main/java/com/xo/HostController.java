package com.xo;

import java.io.IOException;

import com.xo.ClientSideNetwork.NetworkInterface;
import com.xo.ClientSideNetwork.NetworkJsonParser;
import com.xo.ClientSideNetwork.StatusCode;
import com.xo.Model.Player;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class HostController {


    @FXML
    private Text ErrorText;

    @FXML
    private Button JoinButton;

    @FXML
    private ComboBox<Level> LevelSelection;

    @FXML
    private TextField usernameField;

    @FXML
    public void initialize() {
        LevelSelection.getItems().addAll(Level.EASY, Level.MEDIUM, Level.HARD);
    }

    @FXML
    private void EnterGameQueue(ActionEvent event) {
        String username = usernameField.getText();
        if (username.isBlank()) {
            ErrorText.setText("Enter your name");
            return;
        }
        Level level = LevelSelection.getValue();
        if (level == null) {
            ErrorText.setText("Enter the level ");
            return;
        }


        try {
            NetworkInterface networkInterface = new NetworkInterface("localhost", 1234);
            StatusCode loginStatus = networkInterface.Login(username);
            if (loginStatus.code != 200) {
                ErrorText.setText(loginStatus.message);
                return;
            }
            Player player = NetworkJsonParser.ParseJsonToData(loginStatus.JsonData, Player.class);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("game.fxml")); 


            loader.setControllerFactory(controllerClass -> {
                if (controllerClass == GameController.class) {
                    return new GameController(player, level, networkInterface);
                } else {
                    try {
                        return controllerClass.getDeclaredConstructor().newInstance();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            });

            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("XO Game");
            stage.show();

            } catch (IOException e) {
                e.printStackTrace();
                ErrorText.setText("Failed to load the game");
            }
    }



}
