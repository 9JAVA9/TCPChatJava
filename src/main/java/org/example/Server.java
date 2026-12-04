package org.example;


import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;


public class Server {
    public static void main(String[] args) throws Exception{
        Scanner sc = new Scanner(System.in);

        System.out.println("""
                Setup connection:
                
                Step 1) Enter name
                """);
        System.out.print(">>>");
        String name = sc.nextLine();
        System.out.println("""
                Setup connection:
                
                Step 2) Enter port
                """);
        System.out.print(">>>");
        int port = sc.nextInt();
        System.out.println("____________________");


        ServerSocket server = new ServerSocket(port);
        Socket socket = server.accept();
        Scanner in = new Scanner(socket.getInputStream());
        String nameClient = in.nextLine();
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        out.println(name);



        Runnable scan = () -> {
            String info;
            while(true){
                info = sc.nextLine();
                if (info.isEmpty()){
                    continue;
                }
                if (info.equals("/exit")){
                    break;
                }
                out.println(info);
            }

        };

        Runnable printer = () -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    System.out.println("[" + nameClient + "] " + in.nextLine());
                } catch (NoSuchElementException | IllegalStateException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        };

        Thread scanThread = new Thread(scan, "scanner-Thread");
        scanThread.start();
        Thread printerThread = new Thread(printer, "printer-Thread");
        printerThread.start();

        scanThread.join();

        in.close();
        out.close();
        socket.close();
        server.close();
    }
}
