package com.moviebooking;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/theatres")
public class TheatreServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setContentType("application/json");

        String city = req.getParameter("city");
        PrintWriter out = res.getWriter();

        JSONArray arr = new JSONArray();

        try {
            Connection con = DBConnection.getConnection();

            String query = "SELECT theatre_id, name FROM theatres WHERE location=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, city);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                JSONObject obj = new JSONObject();

                obj.put("theatre_id", rs.getInt("theatre_id"));
                obj.put("name", rs.getString("name"));

                arr.put(obj);
            }

            out.print(arr);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}