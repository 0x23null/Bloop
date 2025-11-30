package client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {
    private Socket socket;
    private BufferedReader bufferedReader;
    private BufferedWriter bufferedWriter;
    private String username;


    public ChatClient(Socket socket, String username) {
        try {
            this.socket = socket;
            this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
            this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.username = username;
        } catch (IOException e) {
            closeEverything();
        }
    }


    public void sendMessage() {
        try {

            bufferedWriter.write("LOGIN:" + username);
            bufferedWriter.newLine();
            bufferedWriter.flush();


            Scanner scanner = new Scanner(System.in);
            while (socket.isConnected()) {
                String messageToSend = scanner.nextLine();


                bufferedWriter.write("MSG:" + messageToSend);
                bufferedWriter.newLine();
                bufferedWriter.flush();
            }
        } catch (IOException e) {
            closeEverything();
        }
    }


    public void listenForMessage() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String msgFromGroupChat;

                while (socket != null && socket.isConnected()) {
                    try {

                        msgFromGroupChat = bufferedReader.readLine();

                        if (msgFromGroupChat == null) {

                            System.out.println("Server đã đóng kết nối!");
                            closeEverything();
                            break;
                        }
                        System.out.println(msgFromGroupChat);

                    } catch (IOException e) {
                        closeEverything();
                        break;
                    }
                }
            }
        }).start();
    }


    public void closeEverything() {
        try {
            if (bufferedReader != null) bufferedReader.close();
            if (bufferedWriter != null) bufferedWriter.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- MAIN METHOD ---
    public static void main(String[] args) throws IOException {

        Scanner scanner = new Scanner(System.in);
        System.out.print("Nhập tên của bạn để vào phòng chat: ");
        String username = scanner.nextLine();


        Socket socket = new Socket("localhost", 2355);


        ChatClient client = new ChatClient(socket, username);


        client.listenForMessage();


        client.sendMessage();
    }
}