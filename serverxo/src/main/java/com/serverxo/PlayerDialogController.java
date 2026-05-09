package com.serverxo;

import com.serverxo.DataBase.Model.Player;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class PlayerDialogController {

    @FXML private TextField usernameField;
    @FXML private Label errorLabel; 

    private static final String USERNAME_REGEX = "^[a-zA-Z0-9]{3,12}$";

    private Stage dialogStage;
    private Player player;
    private boolean saveClicked = false;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setPlayer(Player player) {
        usernameField.setText(player.getUsername());
        this.player = player;
        saveClicked = true;
        dialogStage.close();
        usernameField.textProperty().addListener((observable, oldValue, newValue) -> {
        validateInput(newValue);
        });
    }

    public boolean isSaveClicked() {
        return saveClicked;
    }

    @FXML
    private void handleSave() {
        if (validateInput(usernameField.getText())) {
            player.setUsername(usernameField.getText());
            saveClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean validateInput(String text) {
        if (text == null || text.trim().isEmpty()) {
            showError("Username cannot be empty.");
            return false;
        }

        if (!text.matches(USERNAME_REGEX)) {
            showError("Only letters/numbers, 3-12 chars.");
            return false;
        }

        hideError();
        return true;
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
            usernameField.setStyle("-fx-border-color: red;"); 
        }
    }

    private void hideError() {
        if (errorLabel != null) {
            errorLabel.setVisible(false);
            usernameField.setStyle(""); 
        }
    }
}