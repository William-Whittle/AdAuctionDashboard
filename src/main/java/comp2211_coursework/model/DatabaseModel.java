package comp2211_coursework.model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DatabaseModel {
    private static final Logger logger = LogManager.getLogger(DatabaseModel.class);
    private static DatabaseModel instance;
    private Connection connection;
    public User currentUser;

    /**
     * Constructor to initalise the varaibles to be used in this class
     */
    public DatabaseModel(){
        try {
            String url = System.getProperty("database.url","jdbc:sqlite:identifier.sqlite");     // this should be the path to the database
            connection = DriverManager.getConnection(url);
            logger.info("Database connection is established");

            try (Statement pragma = connection.createStatement()) {
                pragma.execute("PRAGMA journal_mode = WAL");        //this allows for fewer conflicts for locking of databases as we are reading and writing concurrently as it's set to WAL
                pragma.execute("PRAGMA busy_timeout = 5000");       //allow other threads to continue if there is a lock in a thread
            }

            createCampaignTable();
            createImpressionsTable();
            createClickTable();
            createServerTable();
            createUsersTable();
            createSavedFiltersTable();
            //add creation of tables for startup after this or add in main
        } catch (SQLException e) {
            logger.error("Error establishing database connection");
        }
    }

    /**
     * this method ensure that only one database is used to connect to the database at a time thus prohibiting the locking of database connection
     * @return DatabaseModel
     */
    public static synchronized DatabaseModel getInstance() {
        if(instance == null) {
            instance = new DatabaseModel();
        }
        return instance;
    }

    /**
     * getter method for connection
     * @return Connection
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * creation method for campaign table with execpetion/error handling to ensure that nothing is missed
     */
    public void createCampaignTable() {
        String createSQL =
                "CREATE TABLE IF NOT EXISTS campaigns (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL UNIQUE" +
                        ")";
        try(Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            logger.info("Campaigns table created (or already exists).");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating campaigns table" + e.getMessage());
        }
    }
    /**
     * creation method for users table with exception/error handling
     */
    public void createUsersTable() {
        String createSQL =
                "CREATE TABLE IF NOT EXISTS users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "username VARCHAR(50) NOT NULL, " +
                        "password VARCHAR(255) NOT NULL, " +
                        "permission_level TEXT NOT NULL DEFAULT 'viewer' CHECK(permission_level IN ('admin', 'editor', 'viewer')), " +
                        "email TEXT )";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            logger.info("Users table created (or already exists).");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating users table");
        }
    }
    /**
     * creation method for impressions table with exception/error handling and unique to ensure that certain duplicate data is not submitted to the database
     */
    public void createImpressionsTable(){
        String createSQL =
                "CREATE TABLE IF NOT EXISTS impressions (" +
                        "date VARCHAR(50), " +
                        "id BIGINT, " +
                        "gender VARCHAR(20), " +
                        "age_group VARCHAR(20), " +
                        "income VARCHAR(20), " +
                        "context VARCHAR(50), " +
                        "impression_cost DOUBLE, " +
                        "campaign_id INTEGER NOT NULL, " +
                        "FOREIGN KEY(campaign_id) REFERENCES campaigns(id), " +
                        "UNIQUE(date,id)" +
                        ")";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_impressions_id ON impressions(id);");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_campaign_id ON impressions(campaign_id);");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_date ON impressions(date);");
            logger.info("Index on impressions(id) ensured to exist");
            logger.info("Impressions table created (or already exists)");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating impressions table", e);
        }
    }
    /**
     * creation method for click table with exception/error handling and unique to ensure that certain duplicate data is not submitted to the database
     */
    public void createClickTable(){
        String createSQL =
                "CREATE TABLE IF NOT EXISTS click (" +
                        "date VARCHAR(50), " +
                        "id BIGINT, " +
                        "click_cost DOUBLE, " +
                        "campaign_id INTEGER NOT NULL, " +
                        "FOREIGN KEY(campaign_id) REFERENCES campaigns(id), " +
                        "UNIQUE(date,id)" +
                        ")";
        try(Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_click_id ON click(id);");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_campaign_id ON click(campaign_id);");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_date ON click(date);");
            logger.info("Click table created (or already exists)");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating click table");
        }
    }
    /**
     * creation method for server table with exception/error handling and unique to ensure that certain duplicate data is not submitted to the database
     */
    public void createServerTable(){
        String createSQL =
                "CREATE TABLE IF NOT EXISTS server_logs (" +
                        "entry_date VARCHAR(50), " +
                        "id BIGINT, " +
                        "exit_date VARCHAR(50), " +
                        "pages_viewed INT, " +
                        "conversion VARCHAR(20), " +
                        "campaign_id INTEGER NOT NULL, " +
                        "FOREIGN KEY(campaign_id) REFERENCES campaigns(id), " +
                        "UNIQUE(entry_date,id)" +
                        ")";

        try(Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_server_logs_id ON server_logs(id);");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_campaign_id ON server_logs(campaign_id);");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS idx_date ON server_logs(entry_date);");
            logger.info("Server logs table created (or already exists)");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating server_logs table");
        }
    }

    /**
     * this methods adds users to the database given a username and password so it is used for the sign in scene
     * @param username
     * @param password
     * @return boolean
     */
    public Boolean addUser(String username, String password) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try {
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, username);
            statement.setString(2, password);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            logger.error("Failed to insert new user");
            return false;
        }
    }

    /**
     *
     * @param username
     * @param password
     * @return boolean
     */
    public boolean validateUser(String username, String password) {
        String sqlStatement = "SELECT id, permission_level FROM users WHERE username='"+username+"' AND password='"+password+"'";
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            if(rs.next()) {
                currentUser = new User(rs.getInt("id"), username, rs.getString("permission_level"));
                logger.info("User Validated and currentUser set: " + username);
                return true;
            } else {
                logger.warn("User validation failed for: " + username);
                return false;
            }
        } catch (SQLException e) {
            logger.error("SQL exception");
        }
        return false;
    }

    /**
     * used to remove a user from the database, used in the settings scene when an admin is in that scene
     * @param username
     * @return boolean
     */
    public boolean removeUser(String username) {
        String sql = "DELETE FROM users where username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, username);
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            logger.error("SQL exception");
            return false;
        }
    }

    /**
     * this methods calls to the database given a username for a user that is a viewer and updates their permission_level to admin
     * @param username
     * @return boolean
     */
    public boolean promoteToAdmin(String username) {
        String sqlStatement = "UPDATE users SET permission_level= ? WHERE username= ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlStatement)){
            statement.setString(1, "admin");
            statement.setString(2,username);
            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            logger.error("SQL exception", e);
        }
        return false;
    }

    /**
     * this is the creation of saved filter for users and links the users id to the id in this table, so it is
     * appropriately connected and can be used to reference it from each of the databases
     *
     * if you want to have multiple saved filters for a user then the table needs to change to include that and would
     * include some filter_id columns so that a given user can check for any filter_id related to that user
     */
    public void createSavedFiltersTable() {
        String createSQL =
                "CREATE TABLE IF NOT EXISTS saved_filters (" +
                        "user_id INTEGER PRIMARY KEY, " +
                        "configuration TEXT NOT NULL, " +
                        "FOREIGN KEY(user_id) REFERENCES users(id)" +
                        ")";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(createSQL);
            logger.info("Saved filters table created (or already exists).");
        } catch (SQLException e) {
            logger.error("SQL Exception while creating saved filters table: " + e.getMessage(), e);
        }
    }

    /** this method allows for saving the configuration to the saved_filters table
     * it should insert a unique configuration related to the user and would have it set in the table
     * if there is already one configuration made in the table then it would be replaced by the new
     * configuration
     *
     * @param userId
     * @param config
     * @return boolean
     */
    public boolean saveFilterConfig(int userId, String config) {
        String sql = "INSERT OR REPLACE INTO saved_filters (user_id, configuration) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, config);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                logger.info("Filter configuration saved for user id: " + userId);
                return true;
            } else {
                logger.warn("No rows affected when saving filter configuration for user id: " + userId);
                return false;
            }
        } catch (SQLException e) {
            logger.error("SQL Exception while saving filter configuration: " + e.getMessage(), e);
            return false;
        }
    }

    /**
     * it retrieves the String of the filter related to the users id
     * @param userId
     * @return String of the saved filter configuration
     */
    public String getSaveFilterConfig(int userId){
        String sql = "SELECT configuration FROM saved_filters where user_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1,userId);
            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()) {
                return resultSet.getString("configuration");
            }
        } catch (SQLException e) {
            logger.error("SQL Exception while retrieving saved filter configuration" + e.getMessage(), e);
        }
        return null;
    }

    /**
     * this will update the given users email from null to their email and holds their email in the users table for later retrieval
     * @param userId
     * @param email
     * @return boolean true if email has been updated accordingly
     */
    public boolean updateEmail(int userId, String email) {
        String sql = "UPDATE users SET email = ? where id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1,email);
            statement.setInt(2,userId);
            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            logger.error("SQL Exception while updating email address in users table" + e.getMessage(), e);
        } return false;
    }

    /**
     * gets the email from the users table to autofill the text field when importing csv files for ease and QOL benefits
     * @param userId
     * @return
     */
    public String getEmailUsers(int userId) {
        String sql = "SELECT email FROM users where id = ?";
        try(PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1,userId);
            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()) {
                return resultSet.getString("email");
            }
        } catch (SQLException e) {
            logger.error("SQL Exception while retriving the email address" + e.getMessage(), e);
        } return null;
    }

    /**
     * inserts the campiagn name into the campaign table that auto increments the id to be unique and not need to have it set in the code manually
     * @param name
     * @return int of the campaign id
     */
    public int insertCampaign(String name) {
        String sql = "INSERT OR IGNORE INTO campaigns(name) VALUES(?)";
        try(PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, name);
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            logger.error("Failed to insert campaign" + e.getMessage());
            return -1;
        }
        String selectSql = "SELECT id FROM campaigns WHERE name = ?";
        try(PreparedStatement statement1 = connection.prepareStatement(selectSql)) {
            statement1.setString(1, name);
            ResultSet resultSet = statement1.executeQuery();
            if(resultSet.next()) {
                return resultSet.getInt("id");
            }
        } catch (SQLException e) {
            logger.error("Failed to fetch campaign id",e);
        }
        return -1;
    }

    /**
     * this methods get users from the user table that are all viewers to be added to the settings scene for the admin view
     * @return List of all the users that are "viewers"
     * @throws SQLException
     */
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, permission_level FROM users where permission_level = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "viewer");
            try(ResultSet resultSet = statement.executeQuery()) {
                while(resultSet.next()) {
                    users.add(new User(resultSet.getInt("id"),resultSet.getString("username"), resultSet.getString("permission_level")));
                }
            }
        }
        return users;
    }

    /**
     *this is an auto shutdown method ot not clutter and corrupt connection to the database and ensure retention of quality data
     */
    public void shutdown() {
        try {
            if (connection != null && !connection.isClosed()) {
                try (Statement pragma = connection.createStatement()) {
                    pragma.execute("PRAGMA wal_checkpoint(FULL)");
                } catch (SQLException ex) {
                    logger.warn("Failed to checkpoint WAL", ex);
                }
                connection.close();
                logger.info("Database connection closed.");
            }
        } catch (SQLException e) {
            logger.error("Error while closing the database connection", e);
        }
    }

}
