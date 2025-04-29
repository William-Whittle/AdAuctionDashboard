package comp2211_coursework;

import comp2211_coursework.model.DatabaseModel;

import java.sql.*;
import java.util.Random;


import comp2211_coursework.model.User;
import comp2211_coursework.util.SessionHandler;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.*;

public class DatabaseModelTest {
    private static DatabaseModel db;
    private static Connection connection;

    /**
     * Setup actions executed before any test methods are run
     * ensures initalisation of the database model and connection for the proper testing
     */
    @BeforeClass
    public static void setUpDB() {
        db = DatabaseModel.getInstance();
        connection = db.getConnection();
        assertNotNull("Database connection has not been established", connection);
    }

    /**
     * Test ensuring that the impressions table was made upon the creation of database model object
     * @throws SQLException
     */
    @Test
    public void testImpressionsTables() throws SQLException {
        //Assume creation methods are in the constructor
        try (ResultSet rs = connection.createStatement().executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='impressions'")) {
            assertTrue("Impressions table does not exists", rs.next());
        }
    }

    /**
     * Test ensuring that the user table was made upon the creation of database model object
     * @throws SQLException
     */
    @Test
    public void testUserTables() throws SQLException {
        //Assume creation methods are in the constructor
        try (ResultSet rs = connection.createStatement().executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='users'")) {
            assertTrue("Users table does not exists", rs.next());
        }
    }

    /**
     * Test ensuring that the clicks table was made upon the creation of database model object
     * @throws SQLException
     */
    @Test
    public void testClickTables() throws SQLException {
        //Assume creation methods are in the constructor
        try (ResultSet rs = connection.createStatement().executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='click'")) {
            assertTrue("Clicks table does not exists", rs.next());
        }
    }

    /**
     * Test ensuring that the server_logs table was made upon the creation of database model object
     * @throws SQLException
     */
    @Test
    public void testServerTables() throws SQLException {
        //Assume creation methods are in the constructor
        try (ResultSet rs = connection.createStatement().executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='server_logs'")) {
            assertTrue("Server table does not exists", rs.next());
        }
    }

    /**
     * Test ensuring that the saved_filters table was made upon the creation of database model object
     * @throws SQLException
     */
    @Test
    public void testSavedFiltersTable() throws SQLException {
        //Assume creation methods are in the constructor
        try (ResultSet rs = connection.createStatement().executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='saved_filters'")) {
            assertTrue("Saved filters table does not exists", rs.next());
        }
    }

    /**
     * Test case is for testing if saved configurations are stored in the database and stays there for needed
     * retrival later on and the deletion of that created user
     * 
     * this test is used to simulate a scenario of a user adding their configuration and deleting the configuration
     * @throws SQLException
     */

    @Test
    public void testSavedConfig() throws SQLException {
        int randomUserId = new Random().nextInt(10000) + 1;
        String expectedConfig = "{\"age\":25}";
        //ensure that the randomly created user has been saved with a certain configuration
        boolean saved = db.saveFilterConfig(randomUserId, expectedConfig);
        assertTrue("Filter configuration should be saved successfully", saved);

        // Now verify that the saved filter configuration is in the database.
        String query = "SELECT configuration FROM saved_filters WHERE user_id = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setInt(1, randomUserId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                assertTrue("There should be a record for the random user", resultSet.next());
                String actualConfig = resultSet.getString("configuration");
                assertEquals("The configuration should match", expectedConfig, actualConfig);
            }
        }
        // deletion of the created user, done so to not incorrectly populate the filter database with random users
        String deletion = "DELETE FROM saved_filters WHERE user_id = ?";
        try (PreparedStatement preparedStatement1 = connection.prepareStatement(deletion)) {
            preparedStatement1.setInt(1, randomUserId);
            int rowsDeleted = preparedStatement1.executeUpdate();
            assertTrue("At least one row should be deleted", rowsDeleted > 0);
        }
    }

    @Test

    /**
     * AfterClass for this method that will run after all the tests for cleanup
     * needed for closing database connection.
     */
    @AfterClass
    public static void tearDownClass() throws SQLException{
        if(connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
