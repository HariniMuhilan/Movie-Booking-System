package com.moviebooking;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {
        Connection conn = null;

        try {
            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to DB
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/movie_booking_system",
                "root",
                "root"
            );

            System.out.println("Connected to database!");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return conn;
    }
}