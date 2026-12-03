package org.example;


import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;


public class Server {
    public static void main(String[] args) throws Exception{
        ServerSocket server = new ServerSocket(8080);
        Socket socket = server.accept();
        Scanner in = new Scanner(socket.getInputStream());
        Scanner sc = new Scanner(System.in);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        Runnable scan = () -> {
            String info;
            while(true){
                info = sc.nextLine();
                if (info.equals("/exit")){
                    break;
                }
                out.println(info);
            }

        };

        Runnable printer = () -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    System.out.println("[CLIENT] " + in.nextLine());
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
