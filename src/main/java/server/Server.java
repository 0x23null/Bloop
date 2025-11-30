package server;

import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class Server {
//Khac nhau giua tao static list ngoai nay va trong main
    public static List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        ServerSocket severSocket = new ServerSocket(2355);
        System.out.println("Started server.Server. Waiting for user");

        while (true) {
            Socket socket = severSocket.accept();
            System.out.println("Got connected" + socket);
            ClientHandler clientHandler = new ClientHandler(socket);
            clients.add(clientHandler);

            new Thread(clientHandler).start();
        }
    }
}
