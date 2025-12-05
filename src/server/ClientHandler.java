/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 *
 * @author PC
 */
public class ClientHandler extends Thread {
     private Socket socket;
    private user userService = new user();

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }
 @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            out.println("CONNECTED");

            String request;
            while ((request = in.readLine()) != null) {
                System.out.println("Client gui: " + request);

                String[] parts = request.split("\\|");
                String command = parts[0];

                switch (command) {
                    case "REGISTER": {
                        String mssv = parts[1];
                        String name = parts[2];
                        String pass = parts[3];
                        String role = parts[4];

                        String result = userService.register(mssv, name, pass, role);
                        out.println(result);
                        break;
                    }

                    case "LOGIN": {
                        String mssv = parts[1];
                        String pass = parts[2];

                        String result = userService.login(mssv, pass);
                        out.println(result);
                        break;
                    }

                    default:
                        out.println("ERROR|khong hop le!");
                }
            }

        } catch (Exception e) {
            System.out.println("Loi client!");
        }
    }
}
