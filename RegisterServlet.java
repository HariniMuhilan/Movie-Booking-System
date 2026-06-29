package com.moviebooking;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    // CORS
    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setContentType("application/json");

        try {
            BufferedReader reader = req.getReader();
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            String body = sb.toString();

            String email = body.split("\"email\":\"")[1].split("\"")[0];
            String password = body.split("\"password\":\"")[1].split("\"")[0];

            Connection conn = DBConnection.getConnection();

            String query = "INSERT INTO users (email, password) VALUES (?, ?)";
            PreparedStatement pst = conn.prepareStatement(query);

            pst.setString(1, email);
            pst.setString(2, password);

            pst.executeUpdate();

            res.getWriter().write("{\"message\":\"User registered successfully\"}");

        } catch (Exception e) {
            e.printStackTrace();
            res.getWriter().write("{\"error\":\"Registration failed\"}");
        }
    }
}