package comp2211_coursework.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DatabaseModel {
    private static final Logger logger = LogManager.getLogger(DatabaseModel.class);
    private Connection connection;
    public DatabaseModel(){
        try {
            String url = "jdbc:sqlite:C:\\Users\\user\\Desktop\\comp2211_cw\\identifier.sqlite";     // this should be the path to the database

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
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "username VARCHAR(50) NOT NULL, " +
                        "password VARCHAR(255) NOT NULL, " +
                        "permission_level TEXT NOT NULL DEFAULT 'viewer' CHECK(permission_level IN ('admin', 'editor', 'viewer'))" +
                        ")";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            logger.info("Users table created (or already exists).");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating users table");
        }
    }
    public void createImpressionsTable(){
        String createSQL =
                "CREATE TABLE IF NOT EXISTS impressions (" +
                        "date VARCHAR(50), " +
                        "id BIGINT, " +
                        "gender VARCHAR(20), " +
                        "age_group VARCHAR(20), " +
                        "income VARCHAR(20), " +
                        "context VARCHAR(50), " +
                        "impression_cost DOUBLE)";

        try(Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            logger.info("Impressions table created (or already exists)");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating impressions table" , e);
        }
    }
    public void createClickTable(){
        String createSQL =
                "CREATE TABLE IF NOT EXISTS click (" +
                        "date VARCHAR(50), " +
                        "id BIGINT, " +
                        "click_cost DOUBLE)";

        try(Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            logger.info("Click table created (or already exists)");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating click table");
        }
    }
    public void createServerTable(){
        String createSQL =
                "CREATE TABLE IF NOT EXISTS server_logs (" +
                        "entry_date VARCHAR(50), " +
                        "id BIGINT, " +
                        "exit_date VARCHAR(50), " +
                        "pages_viewed INT, " +
                        "conversion VARCHAR(20)" +
                        ")";

        try(Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            logger.info("Server logs table created (or already exists)");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating server_logs table");
        }
    }
    public static void main(String[] args) {
        DatabaseModel db = new DatabaseModel();
        db.createClickTable();
        db.createServerTable();
        db.createImpressionsTable();
        db.createUsersTable();
        if(db.getConnection() != null) {
            System.out.println("Success time for bed!!!");
        } else {
            System.out.println("fail");
        }
    }
}
