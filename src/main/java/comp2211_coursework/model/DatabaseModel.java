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

    public static synchronized DatabaseModel getInstance() {
        if(instance == null) {
            instance = new DatabaseModel();
        }
        return instance;
    }
    public Connection getConnection() {
        return connection;
    }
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
