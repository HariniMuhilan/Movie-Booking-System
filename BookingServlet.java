package com.moviebooking;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;

@WebServlet("/book")
public class BookingServlet extends HttpServlet {

    // 🔹 CORS PREFLIGHT
    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    // 🔹 MAIN BOOKING API
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setContentType("application/json");

        try {
            // 🔥 READ BODY
            BufferedReader reader = req.getReader();
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            String body = sb.toString();

            // 🔥 PARSE DATA
            int userId = Integer.parseInt(body.split("\"user_id\":")[1].split(",")[0]);
            int showId = Integer.parseInt(body.split("\"show_id\":")[1].split(",")[0]);

            String seatsRaw = body.split("\"seats\":\\[")[1].split("]")[0];
            String[] seatsArr = seatsRaw.replace("\"", "").split(",");

            String seatNumbers = String.join(",", seatsArr);
            int seatCount = seatsArr.length;
            double totalPrice = seatCount * 200;

            Connection conn = DBConnection.getConnection();

            // 🔥 CHECK SHOW EXISTS + AVAILABLE SEATS
            String checkQuery = "SELECT available_seats FROM shows WHERE show_id=?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, showId);

            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                res.getWriter().write("{\"error\":\"Invalid show\"}");
                return;
            }

            int availableSeats = rs.getInt("available_seats");

            if (seatCount > availableSeats) {
                res.getWriter().write("{\"error\":\"Not enough seats available\"}");
                return;
            }

            // 🔥 FETCH ALL BOOKED SEATS
            String bookedQuery = "SELECT seat_numbers FROM bookings WHERE show_id=?";
            PreparedStatement bookedStmt = conn.prepareStatement(bookedQuery);
            bookedStmt.setInt(1, showId);

            ResultSet bookedRs = bookedStmt.executeQuery();

            StringBuilder bookedSeatsBuilder = new StringBuilder();

            while (bookedRs.next()) {
                bookedSeatsBuilder.append(bookedRs.getString("seat_numbers")).append(",");
            }

            String[] bookedArr = bookedSeatsBuilder.toString().split(",");

            // 🔥 EXACT MATCH CHECK (NO BUG)
            for (String s : seatsArr) {
                for (String b : bookedArr) {
                    if (!b.trim().isEmpty() && s.trim().equals(b.trim())) {
                        res.getWriter().write("{\"error\":\"Seat already booked: " + s + "\"}");
                        return;
                    }
                }
            }

            // 🔥 INSERT BOOKING
            String insertQuery = "INSERT INTO bookings (user_id, show_id, seats, total_price, seat_numbers) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(insertQuery);

            pst.setInt(1, userId);
            pst.setInt(2, showId);
            pst.setInt(3, seatCount);
            pst.setDouble(4, totalPrice);
            pst.setString(5, seatNumbers);

            pst.executeUpdate();

            // 🔥 UPDATE AVAILABLE SEATS
            String updateQuery = "UPDATE shows SET available_seats = available_seats - ? WHERE show_id=?";
            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);

            updateStmt.setInt(1, seatCount);
            updateStmt.setInt(2, showId);

            updateStmt.executeUpdate();

            // 🔥 SUCCESS RESPONSE
            res.getWriter().write("{\"message\":\"Booking successful\"}");

        } catch (Exception e) {
            e.printStackTrace();
            res.getWriter().write("{\"error\":\"Server error\"}");
        }
    }
}