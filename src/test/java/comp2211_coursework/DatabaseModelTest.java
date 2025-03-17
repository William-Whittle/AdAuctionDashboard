package comp2211_coursework;

import comp2211_coursework.model.DatabaseModel;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

public class DatabaseModelTest {
    private static DatabaseModel db;
    private static Connection connection;

    /**
     * Setup actions executed before any test methods are run
     * ensures initalisation of the database model and connection for the proper testing
     */
    @BeforeClass
    public static void setUpDB() {
        db = new DatabaseModel();
        connection = db.getConnection();
        assertNotNull("Database connection has not been established", connection);
    }

    /**
     * Test ensuring that the impressions table was made upon the creation of database model object
     * @throws SQLException
     */
    @Test
    public void testImpressionsTables() throws SQLException{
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
    public void testUserTables() throws SQLException{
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
    public void testClickTables() throws SQLException{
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
    public void testServerTables() throws SQLException{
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
    public void testSavedFiltersTable() throws SQLException{
        //Assume creation methods are in the constructor
        try (ResultSet rs = connection.createStatement().executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='saved_filters'")) {
            assertTrue("Saved filters table does not exists", rs.next());
        }
    }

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
