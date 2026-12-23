package ai;

import java.sql.*;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import service.BookingService;

/**
 * CampusAIAssistant:
 * Natural Language Processing (NLP) conversational assistant powered by
 * Vector Space TF-IDF Cosine Similarity, No-Show Classification, and
 * Energy Regression Models.
 */
public class CampusAIAssistant {

    public static class AIResponse {
        private String text;
        private boolean hasAction;
        private String actionType;
        private int suggestedResourceId = -1;

        public AIResponse(String text) {
            this.text = text;
            this.hasAction = false;
        }

        public AIResponse(String text, boolean hasAction, String actionType, int suggestedResourceId) {
            this.text = text;
            this.hasAction = hasAction;
            this.actionType = actionType;
            this.suggestedResourceId = suggestedResourceId;
        }

        public String getText() { return text; }
        public boolean hasAction() { return hasAction; }
        public String getActionType() { return actionType; }
        public int getSuggestedResourceId() { return suggestedResourceId; }
    }

    private NLPQueryEngine nlpEngine = new NLPQueryEngine();
    private EcoEnergyForecaster energyForecaster = new EcoEnergyForecaster();

    private Connection getConnection() throws SQLException {
        return service.DBConnection.getConnection();
    }

    public AIResponse processQuery(String userQuery, int currentUserId, String userRole) {
        if (userQuery == null || userQuery.trim().isEmpty()) {
            return new AIResponse("Hello! How can I assist you with campus bookings today?");
        }

        String query = userQuery.toLowerCase().trim();

        // 1. Greeting
        if (query.matches("^(hi|hello|hey|greetings|good morning|good afternoon).*")) {
            return new AIResponse("Hello! I am your **Campus AI Assistant** 🎓.\n\n" +
                    "I am powered by Machine Learning algorithms to help you:\n" +
                    "• **Semantic Room Discovery** (e.g. *'Need a room for deep learning AI lab exam'*)\n" +
                    "• **No-Show & Attendance Prediction** (e.g. *'What is the cancellation risk?'*)\n" +
                    "• **Demand Forecasting & Congestion** (e.g. *'When are peak hours?'*)\n" +
                    "• **Eco-Energy Footprint** (e.g. *'How much electricity do labs consume today?'*)\n" +
                    "• **My Bookings Status** (e.g. *'Show my bookings'*)\n\n" +
                    "What would you like to explore?");
        }

        // 2. Eco-Energy / Carbon Footprint queries
        if (query.contains("energy") || query.contains("electricity") || query.contains("kwh") || query.contains("carbon") || query.contains("power")) {
            EcoEnergyForecaster.EnergyMetrics em = energyForecaster.computeCampusDailyEnergy(null);
            StringBuilder sb = new StringBuilder();
            sb.append("🌱 **Campus Eco-Energy & Carbon Intelligence Report**:\n\n");
            sb.append(String.format("• **Predicted Electricity Load Today**: **%.1f kWh** (Est. Cost: **₹%.0f**)\n", em.totalKWh, em.estimatedCostINR));
            sb.append(String.format("• **Estimated Carbon Emissions**: **%.1f kg CO₂**\n", em.totalKgCO2));
            sb.append(String.format("• **AI Consolidation Savings Potential**: **%.1f kWh** (Save **₹%.0f/day**)\n\n", em.savedKWhByOptimization, em.savedKWhByOptimization * 8.5));
            sb.append("💡 **Smart Sustainability Insights**:\n");
            for (String insight : em.greenInsights) {
                sb.append("  • ").append(insight).append("\n");
            }
            return new AIResponse(sb.toString());
        }

        // 3. Demand / Forecast queries
        if (query.contains("busiest") || query.contains("peak") || query.contains("forecast") || query.contains("demand") || query.contains("traffic")) {
            DemandForecaster forecaster = new DemandForecaster();
            DemandForecaster.ForecastData fd = forecaster.computeForecast();
            StringBuilder sb = new StringBuilder();
            sb.append("📊 **AI Campus Demand Forecast Summary**:\n\n");
            sb.append(String.format("• **Peak Congestion Hour**: %02d:00 (Predicted load: **%.0f%%**)\n", fd.peakHour, fd.peakPercentage));
            sb.append(String.format("• **Busiest Day**: **%s** with highest weekly reservation density.\n", fd.busiestDay));
            sb.append(String.format("• **Low-Traffic Window**: %02d:00 - %02d:00 (Only **%.0f%%** load, best for maintenance).\n", fd.lowestHour, fd.lowestHour + 1, fd.lowestPercentage));
            sb.append(String.format("• **Most Requested Facility**: **%s**.\n\n", fd.mostDemandedType));
            sb.append("💡 *Tip: Check the 'AI Analytics & Forecast' tab in Admin Dashboard for full visual charts.*");
            return new AIResponse(sb.toString());
        }

        // 4. User's own bookings
        if (query.contains("my booking") || query.contains("my requests") || query.contains("status of my")) {
            return handleUserBookingsQuery(currentUserId);
        }

        // 5. Semantic Natural Language Search via TF-IDF Vectorizer
        List<NLPQueryEngine.MatchResult> tfIdfMatches = nlpEngine.searchByQuery(query, 3);
        if (!tfIdfMatches.isEmpty() && tfIdfMatches.get(0).cosineSimilarity >= 15.0) {
            StringBuilder sb = new StringBuilder();
            sb.append("🔬 **NLP Semantic Vector Search Results** (TF-IDF Cosine Similarity):\n\n");
            for (int i = 0; i < tfIdfMatches.size(); i++) {
                NLPQueryEngine.MatchResult m = tfIdfMatches.get(i);
                sb.append(String.format("**%d. %s** (%s, %d seats)\n", i + 1, m.name, m.type, m.capacity));
                sb.append(String.format("   • Semantic Vector Match: **%.1f%%** Cosine Confidence\n", m.cosineSimilarity));
            }
            sb.append("\n💡 *Matched based on natural language equipment and purpose similarity.*");
            return new AIResponse(sb.toString(), true, "NLP_MATCH", tfIdfMatches.get(0).resourceId);
        }

        // 6. Recommendation / Find Room Query
        if (query.contains("find") || query.contains("recommend") || query.contains("book") || query.contains("available") || query.contains("free room")) {
            return handleRecommendationQuery(query, currentUserId);
        }

        // 7. General Help
        if (query.contains("help") || query.contains("how to") || query.contains("what can you")) {
            return new AIResponse("💡 **Campus AI Quick Commands Guide**:\n\n" +
                    "1. *'Find a lab tomorrow at 10:00'* -> Recommends optimal labs with clash check.\n" +
                    "2. *'Room for deep learning GPU test'* -> NLP Semantic Vector Space matching.\n" +
                    "3. *'How much electricity do facilities use?'* -> Eco-Energy & Carbon Forecaster.\n" +
                    "4. *'What are the peak hours?'* -> AI temporal load analysis.\n" +
                    "5. *'Show my bookings'* -> Lists your active campus reservations.");
        }

        // Fallback with intelligent suggestions
        return new AIResponse("I understand you are asking about campus scheduling. Try asking:\n" +
                "• *'Find a lab for 40 students tomorrow at 10 AM'*\n" +
                "• *'Room for machine learning coding test'*\n" +
                "• *'How much energy is consumed today?'*\n" +
                "• *'What are the peak congestion hours?'*");
    }

    private AIResponse handleUserBookingsQuery(int userId) {
        try (Connection con = getConnection()) {
            String q = "SELECT b.booking_id, r.resource_name, b.booking_date, b.start_time, b.status " +
                       "FROM bookings b JOIN resources r ON b.resource_id = r.resource_id " +
                       "WHERE b.teacher_id = ? ORDER BY b.booking_date DESC LIMIT 5";
            PreparedStatement ps = con.prepareStatement(q);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder("📋 **Your Recent Bookings**:\n\n");
            int count = 0;
            while (rs.next()) {
                count++;
                sb.append(String.format("• **#%d - %s** on `%s` at `%s` | Status: **%s**\n",
                        rs.getInt("booking_id"),
                        rs.getString("resource_name"),
                        rs.getString("booking_date"),
                        rs.getString("start_time"),
                        rs.getString("status")));
            }

            if (count == 0) {
                return new AIResponse("You do not have any bookings currently recorded in the system. Use **Custom Reservation** or **Express Quick-Book** to book a room!");
            }
            return new AIResponse(sb.toString());

        } catch (SQLException e) {
            return new AIResponse("Could not retrieve bookings: " + e.getMessage());
        }
    }

    private AIResponse handleRecommendationQuery(String query, int userId) {
        int capacity = 0;
        Matcher capMatcher = Pattern.compile("(\\d+)\\s*(students|people|attendees|seats|persons)").matcher(query);
        if (capMatcher.find()) {
            capacity = Integer.parseInt(capMatcher.group(1));
        } else {
            Matcher numMatcher = Pattern.compile("for\\s+(\\d+)").matcher(query);
            if (numMatcher.find()) {
                capacity = Integer.parseInt(numMatcher.group(1));
            }
        }

        String type = "Any";
        if (query.contains("lab")) type = "Lab";
        else if (query.contains("classroom") || query.contains("class")) type = "Classroom";
        else if (query.contains("seminar") || query.contains("auditorium") || query.contains("hall")) type = "Seminar Hall";
        else if (query.contains("conference")) type = "Conference Room";

        LocalDate targetDate = LocalDate.now();
        if (query.contains("tomorrow")) {
            targetDate = targetDate.plusDays(1);
        } else {
            Matcher dateMatcher = Pattern.compile("(\\d{4}-\\d{2}-\\d{2})").matcher(query);
            if (dateMatcher.find()) {
                try { targetDate = LocalDate.parse(dateMatcher.group(1)); } catch (Exception ignored) {}
            }
        }

        String startTime = "10:00:00";
        String endTime = "11:00:00";
        Matcher timeMatcher = Pattern.compile("(?:at|from)?\\s*(\\b\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)\\b", Pattern.CASE_INSENSITIVE).matcher(query);
        boolean foundTime = false;
        if (timeMatcher.find()) {
            int hour = Integer.parseInt(timeMatcher.group(1));
            String ampm = timeMatcher.group(3);
            if ("pm".equalsIgnoreCase(ampm) && hour < 12) hour += 12;
            if ("am".equalsIgnoreCase(ampm) && hour == 12) hour = 0;
            if (hour >= 0 && hour <= 23) {
                startTime = String.format("%02d:00:00", hour);
                endTime = String.format("%02d:00:00", Math.min(23, hour + 1));
                foundTime = true;
            }
        }
        if (!foundTime) {
            Matcher explicitTime = Pattern.compile("\\b(\\d{1,2}):(\\d{2})\\b").matcher(query);
            if (explicitTime.find()) {
                int hour = Integer.parseInt(explicitTime.group(1));
                if (hour >= 0 && hour <= 23) {
                    startTime = String.format("%02d:00:00", hour);
                    endTime = String.format("%02d:00:00", Math.min(23, hour + 1));
                }
            }
        }

        RoomRecommender recommender = new RoomRecommender();
        List<RoomRecommender.Recommendation> recs = recommender.recommendRooms(
                userId, type, capacity, targetDate.toString(), startTime, endTime);

        if (recs.isEmpty()) {
            return new AIResponse("⚠️ No available rooms found matching your criteria (" + type +
                    (capacity > 0 ? ", " + capacity + " seats" : "") +
                    ") on " + targetDate + " at " + startTime + ".\n" +
                    "Try selecting a different time slot or facility type.");
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("✨ **AI Recommendation Engine Results** for `%s` (%s to %s):\n\n",
                targetDate, startTime, endTime));

        RoomRecommender.Recommendation top = recs.get(0);
        for (int i = 0; i < Math.min(3, recs.size()); i++) {
            RoomRecommender.Recommendation r = recs.get(i);
            sb.append(String.format("**%d. %s** (%s, %d seats)\n", i + 1, r.getResourceName(), r.getResourceType(), r.getCapacity()));
            sb.append(String.format("   • Match Score: **%.1f%%** %s\n", r.getMatchScore(), r.getPrimaryBadge()));
            if (!r.getReasons().isEmpty()) {
                sb.append(String.format("   • Reasoning: *%s*\n", String.join(", ", r.getReasons())));
            }
            sb.append("\n");
        }

        sb.append(String.format("💡 **Top Suggestion**: Room **%s** is rated best for your needs.", top.getResourceName()));
        return new AIResponse(sb.toString(), true, "RECOMMENDATION", top.getResourceId());
    }
}
