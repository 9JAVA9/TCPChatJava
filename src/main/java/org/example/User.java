package org.example;

import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;
import java.io.PrintWriter;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class User {
    private String name;
    static int id = 0;
    private int userID;
    private Scanner in;
    private PrintWriter out;
    static BlockingQueue<String> queue;


    User(Socket socket, BlockingQueue<String> queue) throws IOException {
        User.queue = queue;
        id++;
        this.userID = id;
        in = new Scanner(socket.getInputStream());
        out = new PrintWriter(socket.getOutputStream(), true);
        name = in.nextLine();
        System.out.println("Created Object:" + this.name + "/"+this.userID);
    }
    public void startListenMessages(){
        Runnable getMessages = () -> {
            System.out.println("Started: "+ Thread.currentThread().getName());
            while(true){
                String newMessage = in.nextLine();
                System.out.println("Get message!"+newMessage);
                if (newMessage.isEmpty()){
                    continue;
                    }
                String mess = "["+name+"]: " + newMessage;
                try {
                    queue.put(mess);
                    System.out.println("Put to quere:"+mess);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

            }
        };

        Thread mess = new Thread(getMessages ,"UserMess-" + name + "-" + userID);
        mess.start();
    }
    public void sendMessage(String mess){
        out.println(mess);
    }


    public String getName() {
        return name;
    }

    public int getUserID() {
        return userID;
    }
}
