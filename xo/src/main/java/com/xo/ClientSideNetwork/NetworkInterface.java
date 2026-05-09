package com.xo.ClientSideNetwork;

import java.io.IOException;
import java.net.Socket;

import com.xo.Level;

public class NetworkInterface {
    public ClientSocket clientSocket;

    public NetworkInterface(String host, int port) throws IOException {
        try {
            System.out.println("Connecting to server...");
            Socket socket = new Socket(host, port);
            clientSocket = new ClientSocket(socket);
            System.out.println("Connected to server.");
        } catch (IOException e) {
            System.out.println("Failed to connect to server: " + e.getMessage());
            throw e;
        }
    }
    public StatusCode writeToServer(ServerRequest request) {
        try {
            clientSocket.write(request);
            return clientSocket.read();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Failed to communicate with server: " + e.getMessage());
            return null;
        }
    }

    public StatusCode Login(String username){
        ServerRequest request = new ServerRequest("Login", username);
        return writeToServer(request);

    }

    public StatusCode makeMove(int id,int gameId, int row, int col) {
        ServerRequest request = new ServerRequest("MakeMove", new Move(id, gameId, row, col));
        return writeToServer(request);
    }

    public StatusCode getCurrentMove(int id,int gameId) {
        ServerRequest request = new ServerRequest("GetCurrentMove", new Move(id, gameId, -1, -1));

        return writeToServer(request);


    }

    public StatusCode JoinGameQueue(int id, Level level) {
        String payload=NetworkJsonParser.CreateJsonField("playerId", id);
        payload=NetworkJsonParser.AddFieldToJson(payload, "level", level);
        ServerRequest request = new ServerRequest("JoinGameQueue");
        request.JsonData=payload;
        return writeToServer(request);
    }
    public StatusCode isInGame(int id) {
        ServerRequest request = new ServerRequest("IsInGame", id);
        return writeToServer(request);
    }

    public void close() {
        clientSocket.close();
    }


}
