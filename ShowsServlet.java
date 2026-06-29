package com.moviebooking;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/shows")
public class ShowsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setContentType("application/json");

        String movieId = req.getParameter("movie_id");
        PrintWriter out = res.getWriter();

        JSONArray arr = new JSONArray();

        try {
            Connection con = DBConnection.getConnection();

            String query = "SELECT show_id, show_time FROM shows WHERE movie_id=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setInt(1, Integer.parseInt(movieId));

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                JSONObject obj = new JSONObject();

                obj.put("show_id", rs.getInt("show_id"));
                obj.put("show_time", rs.getString("show_time"));

                arr.put(obj);
            }

            out.print(arr);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}