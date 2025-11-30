package server;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable{
    private Socket socket;
    private BufferedReader bufferedReader;
    private BufferedWriter bufferedWriter;
    private String clientName;

    public ClientHandler(Socket socket) {
        try {
            this.socket = socket;
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) {
            closeEverything();
        }
    }

    private void closeEverything() {
        Server.clients.remove(this);
        broadCastMessage("server.Server: " + clientName + "has left.");

        try {
            if (bufferedReader != null) bufferedReader.close();
            if (bufferedWriter != null) bufferedWriter.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void run() {
        String messageFromClient;
        try {
            while((messageFromClient = bufferedReader.readLine()) != null) {
                if (messageFromClient.startsWith("LOGIN:")) {
                    String name = messageFromClient.substring(6);
                    this.clientName = name;
                }
                else if (messageFromClient.startsWith("MSG:")) {
                    if (this.clientName.equals("Anonymous")) {
                        sendMessageToSelf("SERVER: You must login");
                    } else {
                        String content = messageFromClient.substring(4);
                        broadCastMessage(this.clientName + ":" + content);
                    }
                } else if (messageFromClient.startsWith("EXIT:")) {
                    break;
                }
            }
        } catch(IOException e) {
            closeEverything();
        }
    }

    private void sendMessageToSelf(String s) {
        try {
            this.bufferedWriter.write(s);
            this.bufferedWriter.newLine();
            this.bufferedWriter.flush();
        } catch (IOException e) {
            closeEverything();
        }
    }

    public void broadCastMessage(String messageToSent) {
        for (ClientHandler clientHandler : Server.clients) {
            try {
                if (!clientHandler.clientName.equals(this.clientName)) {
                    clientHandler.bufferedWriter.write(messageToSent);
                    clientHandler.bufferedWriter.newLine();
                    clientHandler.bufferedWriter.flush();
                }
            } catch (IOException e) {
                closeEverything();
            }
        }
    }
}
