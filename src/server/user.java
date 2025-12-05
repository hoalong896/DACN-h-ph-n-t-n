/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package server;

import dataconnect.connection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 *
 * @author PC
 */
public class user {

    public String register(String mssv, String name, String password, String role) {
        try (Connection conn = connection.getConnection()) {

            PreparedStatement check = conn.prepareStatement("SELECT mssv FROM User WHERE mssv=?");
            check.setString(1, mssv);
            if (check.executeQuery().next()) {
                return "ERROR|EXIST|MSSV da ton tai";
            }

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO User (mssv, name, password, role) VALUES (?, ?, ?, ?)");
            ps.setString(1, mssv);
            ps.setString(2, name);
            ps.setString(3, password);
            ps.setString(4, role);
            ps.executeUpdate();

            return "SUCCESS|REGISTER|OK";

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR|SERVER";
        }
    }

    public String login(String mssv, String password) {
        try (Connection conn = connection.getConnection()) {

            PreparedStatement ps = conn.prepareStatement(
                "SELECT role FROM User WHERE mssv=? AND password=?");
            ps.setString(1, mssv);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return "SUCCESS|LOGIN|" + rs.getString("role");
            }

            return "ERROR|LOGIN_FAIL";

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR|SERVER";
        }
    }
}
