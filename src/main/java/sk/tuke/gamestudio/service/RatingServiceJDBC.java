package sk.tuke.gamestudio.service;

import sk.tuke.gamestudio.entity.Rating;

import java.sql.*;

public class RatingServiceJDBC implements RatingService {
    public static final String URL = "jdbc:postgresql://172.24.64.1:5432/gamestudio";
    public static final String USER = "postgres";
    public static final String PASSWORD = "postgres";
    public static final String SELECT_BY_GAME_PLAYER = "SELECT player, game, rating, rated_at FROM rating WHERE game = ? AND player = ?";
    public static final String SELECT_ALL_BY_GAME = "SELECT rating FROM rating WHERE game = ?";
    public static final String UPSERT = "INSERT INTO rating (player, game, rating, rated_at) VALUES (?, ?, ?, ?) " +
            "ON CONFLICT (player, game) DO UPDATE SET rating = EXCLUDED.rating, rated_at = EXCLUDED.rated_at";
    public static final String DELETE = "DELETE FROM rating";

    @Override
    public void setRating(Rating rating) {
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            connection.setAutoCommit(true);
            try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
                statement.setString(1, rating.getPlayer());
                statement.setString(2, rating.getGame());
                statement.setInt(3, rating.getRating());
                statement.setTimestamp(4, new Timestamp(rating.getRatedAt().getTime()));
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RatingException("Problem inserting/updating rating", e);
        }
    }

    @Override
    public int getAverageRating(String game) {
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_BY_GAME)) {
            statement.setString(1, game);
            try (ResultSet rs = statement.executeQuery()) {
                int sum = 0;
                int count = 0;
                while (rs.next()) {
                    sum += rs.getInt(1);
                    count++;
                }
                if (count == 0) {
                    return 0;
                }
                return Math.round((float) sum / count);
            }
        } catch (SQLException e) {
            throw new RatingException("Problem selecting average rating", e);
        }
    }

    @Override
    public int getRating(String game, String player) {
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_GAME_PLAYER)) {
            statement.setString(1, game);
            statement.setString(2, player);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(3);
                }
                return 0;
            }
        } catch (SQLException e) {
            throw new RatingException("Problem selecting rating", e);
        }
    }

    @Override
    public void resetRatings() {
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate(DELETE);
        } catch (SQLException e) {
            throw new RatingException("Problem deleting ratings", e);
        }
    }
}
