package com.moviebooking;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

import org.json.JSONArray;

@WebServlet("/seats")
public class SeatsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setContentType("application/json");

        String showId = req.getParameter("show_id");
        PrintWriter out = res.getWriter();

        JSONArray arr = new JSONArray();

        try {
            Connection con = DBConnection.getConnection();

            String query = "SELECT seat_numbers FROM bookings WHERE show_id=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, Integer.parseInt(showId));

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String seats = rs.getString("seat_numbers");

                String[] split = seats.split(",");

                for (String s : split) {
                    arr.put(s.trim());
                }
            }

            out.print(arr);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}