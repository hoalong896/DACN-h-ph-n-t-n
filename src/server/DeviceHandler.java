package server;

import java.io.*;
import java.net.*;
import java.sql.*;

public class DeviceHandler extends Thread {

    private Socket socket;

    public DeviceHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream())); PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String request;
            while ((request = in.readLine()) != null) {

                System.out.println("SERVER → " + request);

                String[] parts = request.split("\\|");
                String cmd = parts[0];

                switch (cmd) {
                    case "GET_ALL_DEVICE":
                        out.println(getAllDevice());
                        break;

                    case "ADD_DEVICE":
                        if (parts.length < 4) {
                            out.println("ERROR|INVALID_FORMAT");
                        } else {
                            out.println(addDevice(parts));
                        }
                        break;

                    case "DELETE_DEVICE":
                        if (parts.length < 2) {
                            out.println("ERROR|INVALID_FORMAT");
                        } else {
                            out.println(deleteDevice(parts));
                        }
                        break;

                    case "UPDATE_DEVICE":
                        if (parts.length < 4) {
                            out.println("ERROR|INVALID_FORMAT");
                        } else {
                            out.println(updateDevice(parts));
                        }
                        break;

                    default:
                        out.println("ERROR|UNKNOWN_CMD");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:database.db");
    }

    private String getAllDevice() {
        try (Connection conn = connect()) {

            String sql = "SELECT device_code, device_name, status FROM Device";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();

            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                sb.append(rs.getString("device_code")).append(",")
                        .append(rs.getString("device_name")).append(",")
                        .append(rs.getString("status"))
                        .append("\n");
            }

            if (!hasData) {
                return "EMPTY";
            }

            sb.append("END");
            return sb.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR|DB_FAIL";
        }
    }

    private String addDevice(String[] parts) {
        try (Connection conn = connect()) {

            // Prevent duplicate key
            String check = "SELECT COUNT(*) FROM Device WHERE device_code = ?";
            PreparedStatement exist = conn.prepareStatement(check);
            exist.setString(1, parts[1]);
            ResultSet rs = exist.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return "ERROR|EXISTS";
            }

            String sql = "INSERT INTO Device(device_code, device_name, status) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, parts[1]);
            ps.setString(2, parts[2]);
            ps.setString(3, parts[3]);

            ps.executeUpdate();
            return "OK|ADDED";

        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    private String deleteDevice(String[] parts) {
        try (Connection conn = connect()) {
            String sql = "DELETE FROM Device WHERE device_code = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, parts[1]);

            int rows = ps.executeUpdate();
            return rows > 0 ? "OK|DELETED" : "ERROR|NOT_FOUND";

        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    private String updateDevice(String[] parts) {
        try (Connection conn = connect()) {
            String sql = "UPDATE Device SET device_name = ?, status = ? WHERE device_code = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, parts[2]);
            ps.setString(2, parts[3]);
            ps.setString(3, parts[1]);

            int rows = ps.executeUpdate();
            return rows > 0 ? "OK|UPDATED" : "ERROR|NOT_FOUND";

        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }
}
