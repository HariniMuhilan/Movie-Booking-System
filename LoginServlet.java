package com.moviebooking;

import java.io.BufferedReader;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    // 🔹 HANDLE CORS PREFLIGHT (VERY IMPORTANT)
    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    // 🔹 POST (FROM REACT)
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // CORS HEADERS
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");

        try {
            // READ JSON BODY
            BufferedReader reader = req.getReader();
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            String body = sb.toString();

            // EXTRACT DATA
            String email = body.split("\"email\":\"")[1].split("\"")[0];
            String password = body.split("\"password\":\"")[1].split("\"")[0];

            // CALL SERVICE
            UserService service = new UserService();
            int userId = service.loginUser(email, password);

            // RESPONSE
            res.setContentType("application/json");

            if (userId != -1) {
                res.getWriter().write("{\"user_id\": " + userId + "}");
            } else {
                res.getWriter().write("{\"error\": \"Invalid credentials\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 GET (FOR TESTING IN BROWSER)
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");

        res.setContentType("application/json");

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        UserService service = new UserService();
        int userId = service.loginUser(email, password);

        if (userId != -1) {
            res.getWriter().write("{\"user_id\": " + userId + "}");
        } else {
            res.getWriter().write("{\"error\": \"Invalid credentials\"}");
        }
    }
}