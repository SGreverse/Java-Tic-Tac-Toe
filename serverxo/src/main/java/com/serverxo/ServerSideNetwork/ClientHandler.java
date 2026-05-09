package com.serverxo.ServerSideNetwork;
import java.io.IOException;
import java.net.Socket;

import com.serverxo.BusinessLogic.BusinessInterface;
import com.serverxo.DataBase.Model.Player;
public class ClientHandler implements Runnable {

    private final ClientSocket clientsocket;
    private int id=-1;
    private boolean IsRunning=true;

    public ClientHandler(Socket socket) throws IOException {
        this.clientsocket = new ClientSocket(socket);
        this.id=-1;
    }

    @Override
    public void run()  {
        while(IsRunning){
            try{
                ServerRequest request=clientsocket.read();

                StatusCode result=BusinessInterface.decideAction(request);

                if(this.id==-1 && result.code==200 && request.ActionType.equals("Login")){
                    this.id=NetworkJsonParser.ParseJsonToData(result.JsonData, Player.class).id;
                    Server.SetNewMapEntry(this.id, this);
                }
                
                Server.Notify(id);
                clientsocket.write(result);
            }
            catch( IOException | ClassNotFoundException e){
                this.clientsocket.close();
                break;
            }
        }
    }
    public int GetId() {
        return id;
    }
    public void stop() throws IOException{
        this.IsRunning=false;
        System.out.println("Stopping Client Handler "+this.id);
        this.clientsocket.close();
    }
}