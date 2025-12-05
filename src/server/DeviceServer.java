package server;

import java.net.ServerSocket;
import java.net.Socket;

public class DeviceServer {

    private static final int PORT = 6000;

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("DeviceServer chay cong " + PORT);

            while (true) {
                Socket client = server.accept();
                System.out.println(" Client ket noi DeviceServer!");

                new DeviceHandler(client).start(); // 
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
