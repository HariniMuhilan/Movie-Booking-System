package com.moviebooking;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

@WebServlet("/bookings")
public class BookingHistoryServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setContentType("application/json");

        PrintWriter out = res.getWriter();

        int userId = Integer.parseInt(req.getParameter("user_id"));

        try {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT b.booking_id, m.title, s.show_time, b.seat_numbers, b.total_price " +
                           "FROM bookings b " +
                           "JOIN shows s ON b.show_id = s.show_id " +
                           "JOIN movies m ON s.movie_id = m.movie_id " +
                           "WHERE b.user_id=?";

            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, userId);

            ResultSet rs = pst.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");

                json.append("{")
                    .append("\"movie\":\"").append(rs.getString("title")).append("\",")
                    .append("\"time\":\"").append(rs.getString("show_time")).append("\",")
                    .append("\"seats\":\"").append(rs.getString("seat_numbers")).append("\",")
                    .append("\"total\":").append(rs.getDouble("total_price"))
                    .append("}");

                first = false;
            }

            json.append("]");
            out.write(json.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}