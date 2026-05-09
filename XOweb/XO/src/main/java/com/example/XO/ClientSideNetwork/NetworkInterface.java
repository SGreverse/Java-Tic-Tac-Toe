package com.example.XO.ClientSideNetwork;

import java.io.IOException;
import java.net.Socket;

import com.example.XO.Model.Player;


public class NetworkInterface {
    ClientSocket clientSocket;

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

    public StatusCode GetAllGamesOfUser(int userId){
        ServerRequest request = new ServerRequest("GetAllGamesOfUser", userId);
        return writeToServer(request);

    }
    public StatusCode UpdatePlayer(Player player){
        ServerRequest request = new ServerRequest("UpdatePlayer", player);
        return writeToServer(request);

    }

    public void close() {
        clientSocket.close();
    }


}
