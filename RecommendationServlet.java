@WebServlet("/recommendations")
public class RecommendationServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int userId = Integer.parseInt(request.getParameter("userId"));
        response.setContentType("application/json");

        try {
            Connection conn = DBConnection.getConnection();

            // STEP 1: Find most booked mood
            String moodQuery =
                    "SELECT m.mood_tag FROM bookings b " +
                    "JOIN shows s ON b.show_id = s.show_id " +
                    "JOIN movies m ON s.movie_id = m.movie_id " +
                    "WHERE b.user_id = ? " +
                    "GROUP BY m.mood_tag " +
                    "ORDER BY COUNT(*) DESC LIMIT 1";

            PreparedStatement ps1 = conn.prepareStatement(moodQuery);
            ps1.setInt(1, userId);

            ResultSet rs1 = ps1.executeQuery();

            String mood = null;
            if (rs1.next()) {
                mood = rs1.getString("mood_tag");
            }

            // 🔥 FALLBACK if no booking history
            if (mood == null || mood.isEmpty()) {
                mood = "action"; // default mood
            }

            // STEP 2: Fetch movies of that mood (EXCLUDING already booked)
            String movieQuery =
                    "SELECT m.movie_id, m.title, m.poster_url " +
                    "FROM movies m " +
                    "WHERE m.mood_tag = ? " +
                    "AND m.movie_id NOT IN ( " +
                    "   SELECT s.movie_id FROM bookings b " +
                    "   JOIN shows s ON b.show_id = s.show_id " +
                    "   WHERE b.user_id = ? " +
                    ") " +
                    "LIMIT 5";

            PreparedStatement ps2 = conn.prepareStatement(movieQuery);
            ps2.setString(1, mood);
            ps2.setInt(2, userId); // ✅ THIS WAS MISSING

            ResultSet rs2 = ps2.executeQuery();

            JSONArray arr = new JSONArray();

            while (rs2.next()) {
                JSONObject obj = new JSONObject();
                obj.put("movie_id", rs2.getInt("movie_id"));
                obj.put("title", rs2.getString("title"));
                obj.put("poster_url", rs2.getString("poster_url"));
                arr.put(obj);
            }

            response.getWriter().print(arr);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}