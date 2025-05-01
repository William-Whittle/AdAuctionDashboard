package comp2211_coursework;

import comp2211_coursework.model.DatabaseModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;

public class importComponentTesting {
    private Path tempDbFile;
    private DatabaseModel databaseModel;
    private Controller contoller;

    @Before
    public void setUp() throws Exception {
        tempDbFile = Files.createTempFile("test-db", ".sqlite");
        System.setProperty("database.url", "jdbc:sqlite:" + tempDbFile.toAbsolutePath());
        databaseModel = DatabaseModel.getInstance();
        contoller = new Controller();
    }
    /**
     * component testing for importing functionality we refer to multiple aspects of the application (being controller and database) and ensure that it works accordingly
     * so that when applied to the application the methods work as intended and there is no corruption of data
     * @throws Exception
     */
    @Test
    public void testParseImpression_InsertRows() throws Exception {
        File csv = File.createTempFile("impressions", ".csv");
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(csv))) {
            writer.write("date,id,gender,age_group,income,context,impression_cost\n");
            writer.write("2025-01-01,123,Male,25-34,High,News,0.75\n");
            writer.write("2025-01-02,124,Female,35-44,Medium,Social Media,1.00\n");
        }
        int fakeCampaignId = 7;
        contoller.parseImpression(csv.getAbsolutePath(), fakeCampaignId);

        Connection connection = databaseModel.getConnection();
        try(ResultSet resultSet = connection.createStatement().executeQuery("SELECT date, id, gender, impression_cost, campaign_id FROM impressions ORDER BY id")) {
            assertTrue("first row should exist", resultSet.next());
            assertEquals("2025-01-01", resultSet.getString("date"));
            assertEquals(123L, resultSet.getLong("id"));
            assertEquals("Male", resultSet.getString("gender"));
            assertEquals(0.75, resultSet.getDouble("impression_cost"), 1e-6); //remember delta tolerance for floating point
            assertEquals(7, resultSet.getInt("campaign_id"));

            assertTrue("Second row should exist", resultSet.next());
            assertEquals("2025-01-02", resultSet.getString("date"));
            assertEquals(124L, resultSet.getLong("id"));
            assertEquals("Female", resultSet.getString("gender"));
            assertEquals(1.00, resultSet.getDouble("impression_cost"), 1e-6);
            assertEquals(7, resultSet.getInt("campaign_id"));

            assertFalse("no more rows", resultSet.next());
        }

    }
    @After
    public void teardown() throws Exception {
        databaseModel.shutdown();
        Files.deleteIfExists(tempDbFile);
    }
}