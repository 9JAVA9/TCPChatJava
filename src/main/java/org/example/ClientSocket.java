package org.example;


import java.io.PrintWriter;
import java.net.Socket;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ClientSocket {
    public static void main(String[] args) throws Exception{
        Scanner sc = new Scanner(System.in);
        //setup
        System.out.println("""
                Setup connection:
                
                Step 1) Enter name
                """);
        System.out.print(">>>");

        String name = sc.nextLine();

        System.out.println("""
                Setup connection:
                
                Step 2) Enter ipv4
                """);
        System.out.print(">>>");

        String ip = sc.nextLine();

        System.out.println("""
                Setup connection:
                
                Step 3) Enter port
                """);
        System.out.print(">>>");

        int port = sc.nextInt();
        sc.nextLine();
        System.out.println("____________________");
        System.out.println("Configurations: " + ip + " : " + port);


        Socket socket  = new Socket(ip,port);
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner in = new Scanner(socket.getInputStream());
        out.println(name);
        System.out.println("Connect done!");
        System.out.println("____________________");
        String nameServer = in.nextLine();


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
                    System.out.println("[" + nameServer +"] "+ in.nextLine());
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
    }
}
