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
import java.util.ArrayList;

public class ImportAndMetricIntegrationTest {
    private Path tempDbFile;
    private DatabaseModel databaseModel;
    private DashboardController dashboardController;
    private int campaignId;

    @Before
    public void setUp() throws Exception {
        tempDbFile = Files.createTempFile("integration_test", ".sqlite");
        System.setProperty("database.url", "jdbc:sqlite:" + tempDbFile.toAbsolutePath());
        databaseModel = DatabaseModel.getInstance();
        dashboardController = new DashboardController();
        campaignId = dashboardController.addCampaign("integrationTestCamp");
        assertTrue(campaignId > 0);
    }

    /**
     * this test integrates 2 functions from 2 seperate classes to fulfil a certain outcome in this case we use the dashboard controller methods for certain tasks and relate it to the
     * metric calulator methods in order to show the needed data
     * @throws Exception
     */
    @Test
    public void fullImportAndMetricsFlow() throws Exception {
        File impCSV = File.createTempFile("impressions", ".csv");
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(impCSV))) {
            writer.write("date,id,gender,age_group,income,context,impression_cost\n");
            writer.write("2025-01-01,123,Male,25-34,High,News,0.75\n");
        }
        File clickCSV = File.createTempFile("click", ".csv");
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(clickCSV))) {
            writer.write("date,id,click_cost\n");
            writer.write("2025-01-01,123,0.25\n");
        }
        File serCSV = File.createTempFile("server", ".csv");
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(serCSV))) {
            writer.write("entry_date,id,exit_date,pages_viewed,conversion\n");
            writer.write("2025-01-01,123,2025-01-01,1,Yes\n");
        }

        dashboardController.parseImpression(impCSV.getAbsolutePath(), campaignId);
        dashboardController.parseClick(clickCSV.getAbsolutePath(), campaignId);
        dashboardController.parseServer(serCSV.getAbsolutePath(), campaignId);

        int impressions = dashboardController.getImpressions("All", new ArrayList<>(), campaignId);
        int clicks = dashboardController.getClicks("All", new ArrayList<>(), campaignId);
        int uniques = dashboardController.getUniques("All", new ArrayList<>(), campaignId);
        int conversions = dashboardController.getConversions("All", new ArrayList<>(), campaignId);

        assertEquals(1, impressions);
        assertEquals(1, clicks);
        assertEquals(1, uniques);
        assertEquals(1, conversions);
    }

    @After
    public void teardown() throws Exception {
        databaseModel.shutdown();
        Files.deleteIfExists(tempDbFile);
    }
}