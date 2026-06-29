package com.moviebooking;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserService {

    // LOGIN
    public int loginUser(String email, String password) {
        try {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT * FROM users WHERE email = ? AND password = ?";
            PreparedStatement pst = conn.prepareStatement(query);

            pst.setString(1, email);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                System.out.println("Login successful!");
                return rs.getInt("user_id");
            } else {
                System.out.println("Invalid credentials!");
                return -1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // MOVIES BY MOOD
    public void getMoviesByMood(String mood) {
        try {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT * FROM movies WHERE LOWER(mood_tag) = LOWER(?)";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, mood);

            ResultSet rs = pst.executeQuery();

            System.out.println("\nMovies for mood: " + mood);

            while (rs.next()) {
                System.out.println(
                    "Movie ID: " + rs.getInt("movie_id") + " | " +
                    rs.getString("title")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // SHOWS
    public void getShowsByMovie(int movieId) {
        try {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT * FROM shows WHERE movie_id = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, movieId);

            ResultSet rs = pst.executeQuery();

            System.out.println("\nAvailable Shows:");

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                    "Show ID: " + rs.getInt("show_id") +
                    " | Time: " + rs.getString("show_time") +
                    " | Seats: " + rs.getInt("available_seats")
                );
            }

            if (!found) {
                System.out.println("No shows available.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // GET BOOKED SEATS
    public String getBookedSeats(int showId) {
        String bookedSeats = "";

        try {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT seat_numbers FROM bookings WHERE show_id = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, showId);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                bookedSeats += rs.getString("seat_numbers") + ",";
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return bookedSeats;
    }

    // BOOK SEATS (SAFE + VALIDATION)
    public void bookSeats(int userId, int showId, String seatNumbers) {

        try {
            Connection conn = DBConnection.getConnection();

            // CHECK SHOW EXISTS
            String checkQuery = "SELECT available_seats FROM shows WHERE show_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, showId);

            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Invalid Show ID!");
                return;
            }

            int availableSeats = rs.getInt("available_seats");

            String booked = getBookedSeats(showId);

            String[] selectedSeats = seatNumbers.split(",");

            // CHECK DUPLICATE SEATS
            for (String seat : selectedSeats) {
                if (booked.contains(seat.trim())) {
                    System.out.println("❌ Seat already booked: " + seat);
                    return;
                }
            }

            // CHECK SEAT LIMIT
            if (selectedSeats.length > availableSeats) {
                System.out.println("❌ Not enough seats available!");
                return;
            }

            int seatCount = selectedSeats.length;
            double total = seatCount * 200;

            // INSERT BOOKING
            String insertQuery = "INSERT INTO bookings (user_id, show_id, seats, total_price, seat_numbers) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(insertQuery);

            pst.setInt(1, userId);
            pst.setInt(2, showId);
            pst.setInt(3, seatCount);
            pst.setDouble(4, total);
            pst.setString(5, seatNumbers);

            pst.executeUpdate();

            // UPDATE SEATS
            String updateQuery = "UPDATE shows SET available_seats = available_seats - ? WHERE show_id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);

            updateStmt.setInt(1, seatCount);
            updateStmt.setInt(2, showId);

            updateStmt.executeUpdate();

            System.out.println("✅ Booking successful!");
            System.out.println("Seats: " + seatNumbers);
            System.out.println("Total: " + total);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // VIEW BOOKINGS
    public void viewBookings(int userId) {
        try {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT b.booking_id, m.title, s.show_time, b.seat_numbers, b.total_price " +
                           "FROM bookings b " +
                           "JOIN shows s ON b.show_id = s.show_id " +
                           "JOIN movies m ON s.movie_id = m.movie_id " +
                           "WHERE b.user_id = ?";

            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, userId);

            ResultSet rs = pst.executeQuery();

            System.out.println("\n=== Your Bookings ===");

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                    "Booking ID: " + rs.getInt("booking_id") +
                    " | Movie: " + rs.getString("title") +
                    " | Time: " + rs.getString("show_time") +
                    " | Seats: " + rs.getString("seat_numbers") +
                    " | Total: " + rs.getDouble("total_price")
                );
            }

            if (!found) {
                System.out.println("No bookings found.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // RECOMMEND MOVIES
    public void recommendMovies(int userId) {
        try {
            Connection conn = DBConnection.getConnection();

            String query = "SELECT m.mood_tag, COUNT(*) as count " +
                           "FROM bookings b " +
                           "JOIN shows s ON b.show_id = s.show_id " +
                           "JOIN movies m ON s.movie_id = m.movie_id " +
                           "WHERE b.user_id = ? " +
                           "GROUP BY m.mood_tag " +
                           "ORDER BY count DESC LIMIT 1";

            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, userId);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String mood = rs.getString("mood_tag");

                System.out.println("\n🔥 Recommended (" + mood + " mood):");

                String movieQuery = "SELECT * FROM movies WHERE mood_tag = ?";
                PreparedStatement pst2 = conn.prepareStatement(movieQuery);
                pst2.setString(1, mood);

                ResultSet rs2 = pst2.executeQuery();

                while (rs2.next()) {
                    System.out.println(
                        rs2.getInt("movie_id") + " | " +
                        rs2.getString("title")
                    );
                }

            } else {
                System.out.println("No booking history for recommendation.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void showSeatLayout(int showId) {

        String booked = getBookedSeats(showId);

        System.out.println("\n==== SCREEN ====\n");

        char row = 'A';

        for (int i = 0; i < 5; i++) { // 5 rows
            for (int j = 1; j <= 6; j++) { // 6 seats per row

                String seat = row + String.valueOf(j);

                if (booked.contains(seat)) {
                    System.out.print(" X "); // booked
                } else {
                    System.out.print(" " + seat + " "); // available
                }
            }
            System.out.println();
            row++;
        }

        System.out.println("\nX = Booked | Seat code = Available");
    }
}