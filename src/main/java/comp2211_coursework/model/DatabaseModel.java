package comp2211_coursework.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import comp2211_coursework.Controller;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DatabaseModel {
    private static final Logger logger = LogManager.getLogger(Controller.class);
    private Connection connection;
    public DatabaseModel(){
        try {
            String url = "jdbc:sqlite:theDatabasePATH";     // this should be the path to the database

            connection = DriverManager.getConnection(url);
            logger.info("Database connection is established");
            //add creation of tables for startup after this or add in main
        } catch (SQLException e) {
            logger.error("Error establishing database connection");
        }
    }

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
