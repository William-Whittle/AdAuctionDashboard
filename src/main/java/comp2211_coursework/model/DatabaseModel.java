package comp2211_coursework.model;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DatabaseModel {

    private Connection connection;

    public Connection getConnection() {
        return connection;
    }
    public void createUsersTable() {
        String createSQL =
                "CREATE TABLE IF NOT EXISTS users (" +
                "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                "username VARCHAR(50) NOT NULL, " +
                "password VARCHAR(255) NOT NULL, " +
                "permission_level ENUM('admin', 'editor', 'viewer') NOT NULL DEFAULT 'viewer'"  +
                ")";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            logger.info("Users table created (or already exists).");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating users table");
        }
    }
}
