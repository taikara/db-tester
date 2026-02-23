package com.demo;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

public class DBTester {
	
	public static void main(String[] args) {
		String url, user, pass;

        if (args.length >= 3) {
            // Case 1: Use Command Line Arguments
            url = args[0];
            user = args[1];
            pass = args[2];
            System.out.println("Using credentials from CLI arguments...");
        } else {
            // Case 2: Fallback to properties file
            System.out.println("No CLI args found. Reading db.properties...");
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream("db.properties")) {
                props.load(fis);
                url = props.getProperty("db.url");
                user = props.getProperty("db.user");
                pass = props.getProperty("db.pass");
            } catch (Exception e) {
                System.err.println("Error: Provide 3 args OR a valid db.properties file.");
                return;
            }
        }

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("Connection Successful!");

            Statement stmt = conn.createStatement();

            // Oracle: "SELECT sys_context('USERENV', 'SERVICE_NAME'), sys_context('USERENV', 'CURRENT_SCHEMA') FROM dual"
            // MySQL: "SELECT DATABASE(), SCHEMA()"
            // Postgres: "SELECT current_database(), current_schema()"
            
            String sql = "SELECT sys_context('USERENV', 'SERVICE_NAME'), sys_context('USERENV', 'CURRENT_SCHEMA'), user as login_user FROM dual";
            
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                System.out.println("Service Name: " + rs.getString(1));
                System.out.println("Schema Name: " + rs.getString(2));
                System.out.println("Login user: " + rs.getString(3));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
