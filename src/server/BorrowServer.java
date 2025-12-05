/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BorrowServer {

    private static final int PORT = 5000;


    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);

            while (true) {
                Socket client = server.accept();
                System.out.println("Client connected: " + client.getInetAddress());
                new ClientHandler(client).start();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class ClientHandler extends Thread {

    private Socket socket;

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {

            String request;

            while ((request = in.readLine()) != null) {

                System.out.println("Received: " + request);
                String[] parts = request.split("\\|");

                String action = parts[0];

                switch (action) {

                    case "REGISTER_BORROW":
                        String mssv = parts[1];
                        int deviceId = Integer.parseInt(parts[2]);
                        String borrowDate = parts[3];
                        out.println(registerBorrow(mssv, deviceId, borrowDate));
                        break;

                    case "GET_BORROW_LIST":
                        out.println(getBorrowList(parts[1]));
                        break;

                    default:
                        out.println("ERROR|Unknown command");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    

    private Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:database.db");
    }

    
    private String registerBorrow(String mssv, int deviceId, String borrowDate) {
        try (Connection conn = connect()) {

            
            String check = "SELECT * FROM Borrow WHERE device_id=? AND status!='Đã trả'";
            PreparedStatement psCheck = conn.prepareStatement(check);
            psCheck.setInt(1, deviceId);
            ResultSet rs = psCheck.executeQuery();

            if (rs.next()) {
                return "ERROR|Device already borrowed";
            }

            
            String sql = "INSERT INTO Borrow(mssv, device_id, borrow_date, status) VALUES (?, ?, ?, 'Chờ duyệt')";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, mssv);
            ps.setInt(2, deviceId);
            ps.setString(3, borrowDate);
            ps.executeUpdate();

            return "OK|Borrow added";

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR|Database error";
        }
    }

    
    private String getBorrowList(String mssv) {
        try (Connection conn = connect()) {

            String sql = "SELECT Borrow.borrow_id, Device.device_code, Device.device_name, Borrow.borrow_date, Borrow.status " +
                         "FROM Borrow INNER JOIN Device ON Borrow.device_id = Device.device_id WHERE mssv=?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, mssv);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();

            while (rs.next()) {
                sb.append(rs.getInt("borrow_id")).append(",")
                  .append(rs.getString("device_code")).append(",")
                  .append(rs.getString("device_name")).append(",")
                  .append(rs.getString("borrow_date")).append(",")
                  .append(rs.getString("status")).append("\n");
            }

            sb.append("END");
            return sb.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR|Database error";
        }
    }
}
