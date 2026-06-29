package com.moviebooking;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

import org.json.JSONArray;
import org.json.JSONObject;

@WebServlet("/movies")
public class MoviesServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setContentType("application/json");

        String mood = request.getParameter("mood");
        PrintWriter out = response.getWriter();

        JSONArray arr = new JSONArray();

        try {
            Connection con = DBConnection.getConnection();

            String query = "SELECT movie_id, title, mood_tag, poster_url FROM movies WHERE mood_tag=?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, mood);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                JSONObject obj = new JSONObject();

                obj.put("movie_id", rs.getInt("movie_id"));
                obj.put("title", rs.getString("title"));
                obj.put("mood_tag", rs.getString("mood_tag"));
                obj.put("poster_url", rs.getString("poster_url"));

                arr.put(obj);
            }

            out.print(arr);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}