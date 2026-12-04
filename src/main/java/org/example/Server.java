package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;



public class Server {

    public static void broadcast(String mess, List<User> users){
        for(User user: users){
            user.sendMessage(mess);
        }
    }


    public static void main(String[] args) throws Exception{
        List<User> users = new ArrayList<>();

        BlockingQueue<String> queue = new LinkedBlockingQueue<>();

        ServerSocket server = new ServerSocket(8080);


        Runnable getConnection = () -> {
            while(true){
                try {
                    Socket newConnection = server.accept();
                    System.out.println("New connection:" + newConnection.getInetAddress());
                    User newUser = new User(newConnection, queue);
                    users.add(newUser);
                    newUser.startListenMessages();
                    System.out.println("Start thread:" + newConnection.getInetAddress());

                } catch (IOException e) {
                    System.out.println("Ошибка");
                }
            }
        };

        Runnable getMessages = () -> {
            while (true){
                try {
                    String mess = queue.take();
                    broadcast(mess,users);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        };

        System.out.println("Start server...");

        Thread connection = new Thread(getConnection);
        connection.start();
        Thread messages = new Thread(getMessages);
        messages.start();


    }
}
