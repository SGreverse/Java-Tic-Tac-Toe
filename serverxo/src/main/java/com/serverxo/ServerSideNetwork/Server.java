package com.serverxo.ServerSideNetwork;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.serverxo.BusinessLogic.BusinessInterface;

import javafx.util.Pair;

public class Server {
    ServerSocket host;
    static Map<Integer,Pair<ClientHandler,LocalDateTime>> clientHandleMap=new ConcurrentHashMap<>();
    
    public Server() throws IOException {
        super();
        this.host=new ServerSocket(1234);
        Thread thread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    CheckNotify();
                    Thread.sleep(5000); 
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // Preserve interrupt status
                    break; 
                }
            }
        });
        thread.start();
    }
    public void WaitForConnections(){
        while(true){
            try{
                Socket client= this.host.accept();
                
                ClientHandler handler=new ClientHandler(client);
                Thread thread=new Thread(handler);

                thread.start();

            }
            catch(IOException e){
                System.out.println("Error accepting client connection: " + e.getMessage());
            }
        }
    }
    public static void SetNewMapEntry(int id, ClientHandler handler) {
        clientHandleMap.put(id, new Pair<>(handler,LocalDateTime.now()));

    }
    public static void Notify(int id){
        if(clientHandleMap.containsKey(id)){
            clientHandleMap.put(id, new Pair<>(clientHandleMap.get(id).getKey(), LocalDateTime.now()));
        }
    }

    public void CheckNotify(){
        clientHandleMap.entrySet().removeIf(entry -> {
            Duration duration = Duration.between(entry.getValue().getValue(), LocalDateTime.now());
            if (duration.getSeconds() > 5) {
                try{
                    entry.getValue().getKey().stop();
                    BusinessInterface.PlayerQuit(entry.getKey());
                    return true;
                }
                catch(IOException e){
                    System.out.println(e.getMessage());
                    return true;
                }
            }
            return false;
        });
    }

}
