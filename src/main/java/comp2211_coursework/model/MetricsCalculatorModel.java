package comp2211_coursework.model;

import comp2211_coursework.Controller;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MetricsCalculatorModel {

    Connection connection;
    private static final Logger logger = LogManager.getLogger(MetricsCalculatorModel.class);

    public MetricsCalculatorModel(Connection connection) {
        this.connection = connection;
    }

    public int calculateImpressions() {
        String sqlStatement = "SELECT COUNT(*) FROM impressions";
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("SQL exception");
        }
        return -1;
    }

    public int calculateClicks() {
        String sqlStatement = "SELECT COUNT(*) FROM click";
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("SQL exception");
        }
        return -1;
    }

    public int calculateUniques() {
        String sqlStatement = "SELECT COUNT(DISTINCT id) FROM click";
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("SQL exception");
        }
        return -1;
    }

    public int bounceByPage() {
        String sqlStatement = "SELECT COUNT(*) FROM server_logs WHERE pages_viewed == 1";
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("SQL exception");
        }
        return -1;
    }

    public int bounceByTime() {
        return -1;
    }

    public int calculateConversions() {
        String sqlStatement = "SELECT COUNT(*) FROM server_logs WHERE conversion == 'YES'";
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("SQL exception");
        }
        return -1;
    }

    public int calculateCost() {
        String sqlStatement = "SELECT SUM(click_cost) FROM click";
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("SQL exception");
        }
        return -1;
    }

    public double calculateCTR() {
        return (double) calculateClicks() / calculateImpressions();
    }

    public double calculateCPA() {
        return (double) calculateCost() / calculateConversions();
    }

    public double calculateCPC() {
        return (double) calculateCost() / calculateClicks();
    }

    public double calculateCPM() {
        return (double) calculateCost() * 0.001 / calculateImpressions();
    }

    public double calculateBounceRateByPages() {
        return (double) bounceByPage() / calculateClicks();
    }

    public double calculateBounceRateByTime() {
        return (double) bounceByTime() / calculateClicks();
    }

    // ------ Metrics Over Time --------------

    public ArrayList<Double> impressionInterval(){
        String sqlStatement = "SELECT EXTRACT(DAY FROM date) AS day,"
            + "SUM(impression_cost),"
            + "FROM impressions,"
            + "GROUP BY EXTRACT(DAY FROM date),"
            + "ORDER BY day";
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            ArrayList<Double> data = new ArrayList<>();
            if (rs.next()){
                while (rs.next()){
                    data.add(rs.getDouble(0));
                }
                return data;
            }
        }
        catch (SQLException e){
            logger.error("SQL Exception");
        }
        return new ArrayList<>();
    }
}
