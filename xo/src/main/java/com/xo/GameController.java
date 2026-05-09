package com.xo;

import java.io.IOException;

import com.xo.ClientSideNetwork.Move;
import com.xo.ClientSideNetwork.NetworkInterface;
import com.xo.ClientSideNetwork.NetworkJsonParser;
import com.xo.ClientSideNetwork.StatusCode;
import com.xo.Model.Player;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

//Important Note: GameController is the client meaning it cannot access functions within Game class directly since Game class is in the server side
public class GameController {

    Player player;
    int GameId;
    Level level;
    boolean isMyTurn;
    XOBoard activeBoard;
    private Timeline timeline;

    NetworkInterface NetworkInterface;

    @FXML
    Text Username;

    @FXML
    Text InfoText;

    @FXML
    GridPane XOGrid;

    @FXML
    VBox vboxx;
    
    @FXML
    Button backButton;
    
    @SuppressWarnings("exports")
    public GameController(Player player,Level level,NetworkInterface networkInterface) {
        super();
        this.player = player;
        this.level =level;
        this.NetworkInterface = networkInterface;
    }

    public void initialize() {
        updateText("Waiting for opponent to join...");
        StatusCode status = NetworkInterface.JoinGameQueue(player.id, level);
        if(status.code != 200) {
            updateText("Failed to join game queue: " + status.message);
            return;
        }
         this.Username.setText(player.Username);
        SetTimeline(this::waitForGameStart, 1);

    }

    private void SetTimeline(TimerFunction func, double seconds) {
        KeyFrame keyFrame = new KeyFrame(Duration.seconds(seconds), event -> {
            func.call();
        });

        timeline = new Timeline(keyFrame);

        timeline.setCycleCount(Timeline.INDEFINITE);

        timeline.play();
    }

    public void waitForGameStart() {
        StatusCode status = NetworkInterface.isInGame(player.id);
        if (status.code != 200) {
            return;
        }
        Move currentMove =NetworkJsonParser.ParseJsonToData(status.JsonData, Move.class);

        this.GameId = currentMove.GameId;
        this.isMyTurn = currentMove.PlayerId== player.id;
        this.activeBoard = new XOBoard(this.level.getSize());

        backButton.setVisible(false);
        updateText("");

        timeline.stop();

        StartGame();
    }

    public void StartGame() {
        setUpBoard();
        SetTimeline(this::GameUpdate, 0.5);
    }

    private void setUpBoard() {
        int N = activeBoard.N;
        this.vboxx.setVgrow(XOGrid, Priority.ALWAYS);
        // create grid Rows
        for (int r = 0; r < N; r++) {
            RowConstraints rc = new RowConstraints();
            rc.setVgrow(Priority.ALWAYS); // allow row to grow
            rc.setFillHeight(true); // ask nodes to fill height for row
            // other settings as needed...
            XOGrid.getRowConstraints().add(rc);
        }
        // create grid Columns
        for (int c = 0; c < N; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setHgrow(Priority.ALWAYS); // allow column to grow
            cc.setFillWidth(true); // ask nodes to fill space for column
            XOGrid.getColumnConstraints().add(cc);
        }
        // create Button (with click handler) at each grid cell
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                Button button = new Button();
                button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                // button.getStyleClass().add("xoBtn");
                button.getStyleClass().add("game-button");

                button.setOnAction(event -> btnClick(event));
                button.textProperty().bind(activeBoard.grid[r][c]);
                button.disableProperty().bind(activeBoard.grid[r][c].isNotEmpty());
                XOGrid.add(button, c, r);
            }
        }
    }

    void btnClick(Event event) {
        if (!isMyTurn) {
            updateText("Not your turn!");
            return;
        }
        updateText("");
        Button btn = (Button) event.getSource();
        int row=XOGrid.getRowIndex(btn);
        int col=XOGrid.getColumnIndex(btn);
        StatusCode status = NetworkInterface.makeMove(player.id,this.GameId, row, col);
        if (status.code != 200) {
            updateText(status.message);
        }
        this.activeBoard.setSquare(row, col, "X");
    }

    private void GameUpdate() {
        StatusCode status =NetworkInterface.getCurrentMove(player.id, this.GameId);
        if (status.code == 201) {
            this.timeline.stop();
            Move lastmove=NetworkJsonParser.ParseOneFieldFromJson(status.JsonData, "lastmove", Move.class);
            if(lastmove.Row>-1 && lastmove.Col>-1 && this.activeBoard.isSquareEmpty(lastmove.Row, lastmove.Col)){
                this.activeBoard.setSquare(lastmove.Row, lastmove.Col, "O");
            }
            String state=NetworkJsonParser.ParseOneFieldFromJson(status.JsonData, "gameState", String.class);
            int winner=NetworkJsonParser.ParseOneFieldFromJson(status.JsonData, "winner", Integer.class);
            GameEnded(state,winner);
        } 
        else {
            if (status.code != 200) {
                System.out.println("Error getting game state: " + status.message);
                return;
            }
            Move currentMove = NetworkJsonParser.ParseJsonToData(status.JsonData, Move.class);
            this.isMyTurn = currentMove.PlayerId== player.id;
            if (this.isMyTurn) {
                updateText("Your turn!");
                if (currentMove.Row == -1 || currentMove.Col == -1) {
                    return;
                }
                this.activeBoard.setSquare(currentMove.Row, currentMove.Col, "O");
            } 
            else {
                updateText("Waiting for opponent's move...");
            }
        }
    }

    private void updateText(String text) {
        this.InfoText.setText(text);
    }
    
    private void GameEnded(String state,int winner) {
        if(state.equals("TIE")) {
            updateText("It's a draw!");
        }
        else{
            boolean isWinner = winner == player.id;
            updateText(isWinner ? "You won!" : "You lost!");
        }
        for (Object obj : XOGrid.getChildren()) {
            Button b = (Button) obj;
            b.disableProperty().unbind();
            b.setDisable(true);
        }
        this.NetworkInterface.close();
        backButton.setVisible(true);
        backButton.toFront();
    }

    @FXML
    void onBackToMenu(ActionEvent event) {
        try {
            if(this.timeline!=null){
                this.timeline.stop();
            }
            NetworkInterface.close();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("host.fxml")); 
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            System.out.println("couldnt go back to main menu");
        }
        
    }

}
