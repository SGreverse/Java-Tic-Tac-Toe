package com.serverxo.ServerSideNetwork;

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

    public ServerRequest read() throws IOException,ClassNotFoundException{
        String json=(String) reader.readUTF();
        return NetworkJsonParser.ParseJsonToData(json, ServerRequest.class);
        
    }

    public void write(StatusCode obj) throws IOException,ClassNotFoundException{
        this.writer.writeUTF(NetworkJsonParser.ParseDataTOJson(obj));
        writer.flush();
    }

    public void close(){
        if(this.socket==null || this.socket.isClosed()) {
            return;
        }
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
