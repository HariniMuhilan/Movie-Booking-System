package com.moviebooking;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

@WebServlet("/moods")
public class MoodServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setContentType("application/json");

        PrintWriter out = res.getWriter();

        try {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT DISTINCT mood_tag FROM movies WHERE mood_tag != 'comedy'";
            PreparedStatement pst = conn.prepareStatement(query);

            ResultSet rs = pst.executeQuery();

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) json.append(",");

                json.append("\"")
                    .append(rs.getString("mood_tag"))
                    .append("\"");

                first = false;
            }

            json.append("]");
            out.write(json.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}