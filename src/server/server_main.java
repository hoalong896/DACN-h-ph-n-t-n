package server;

import java.io.*;
import java.net.*;

public class server_main {

    public static void main(String[] args) {
        try {
            ServerSocket server = new ServerSocket(5555);
            System.out.println("Server chay cong 5555...");

            while (true) {
                Socket client = server.accept();
                System.out.println("Client ket noi !");

                new Thread(() -> handleClient(client)).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket) {
        try {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), "UTF-8")
            );

            PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true
            );

            String request = reader.readLine();
            System.out.println("Client gui: " + request);

            if (request == null) {
                writer.println("ERROR|EMPTY");
                return;
            }

            String[] parts = request.split("\\|");
            String cmd = parts[0];

            user u = new user();

            switch (cmd) {

                case "REGISTER":
                    writer.println(u.register(parts[1], parts[2], parts[3], "student"));
                    break;

                case "LOGIN":
                    writer.println(u.login(parts[1], parts[2]));
                    break;

               
                case "REGISTER_BORROW":
                case "GET_BORROW_LIST":
                    writer.println(sendToBorrowServer(request));
                    break;

                default:
                    writer.println("ERROR|UNKNOWN_CMD");
            }

            reader.close();
            writer.close();
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

   
    private static String sendToBorrowServer(String msg) {
        try {
            Socket s = new Socket("localhost", 5000);

            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

            out.println(msg);

            String response = in.readLine();

            s.close();
            return response;

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR|BORROW_SERVER_DOWN";
        }
    }
}
