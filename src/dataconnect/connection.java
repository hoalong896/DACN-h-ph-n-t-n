package dataconnect;

import java.sql.Connection;
import java.sql.DriverManager;

public class connection {
    private static final String DB_PATH = "database.db";

    public static Connection getConnection() {
        try {
            String url = "jdbc:sqlite:" + DB_PATH;
            Connection conn = DriverManager.getConnection(url);
            System.out.println("Connected to SQLite successfully!");
            return conn;
        } catch (Exception e) {
            System.err.println("Connection failed!");
            e.printStackTrace();
            return null;
        }
    }
}
