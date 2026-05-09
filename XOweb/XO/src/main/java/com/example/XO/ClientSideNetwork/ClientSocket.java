package com.example.XO.ClientSideNetwork;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;

public class ClientSocket {
    Socket socket;
    DataInputStream reader;
    DataOutputStream writer;
    public ClientSocket(Socket socket) throws IOException {
        super();

        OutputStream out=socket.getOutputStream();
        this.writer=new DataOutputStream(out);
        writer.flush();
        InputStream in=socket.getInputStream();
        this.reader=new DataInputStream(in);
    }

    public StatusCode read() throws IOException,ClassNotFoundException{
        String json=(String) reader.readUTF();
        System.out.println("Received status: " + json); 
        return NetworkJsonParser.ParseJsonToData(json,StatusCode.class );
    }

    public void write(ServerRequest obj) throws IOException,ClassNotFoundException{
        String json=NetworkJsonParser.ParseDataTOJson(obj);
        writer.writeUTF(json);
        writer.flush();
    }

    public void close(){
        if(this.socket!=null){
            try{
                this.reader.close();
                this.writer.close();
                this.socket.close();
            }
            catch(IOException e){
                System.out.println("Couldnt Close the socket");
            }
        }
    }
}
