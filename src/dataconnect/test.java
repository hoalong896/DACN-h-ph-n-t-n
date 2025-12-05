/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dataconnect;

import dataconnect.connection;
import java.sql.Connection;

/**
 *
 * @author PC
 */
import java.sql.*;

public class test {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:database.db");
            System.out.println("Ket noi  DB OK!");

            DatabaseMetaData meta = conn.getMetaData();
            ResultSet rs = meta.getTables(null, null, "%", null);

            System.out.println("Cac bang co  trong database:");
            while (rs.next()) {
                System.out.println("- " + rs.getString("TABLE_NAME"));
            }

            conn.close();
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }
}

