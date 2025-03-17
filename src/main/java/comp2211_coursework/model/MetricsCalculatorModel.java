package comp2211_coursework.model;

import java.util.ArrayList;

import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MetricsCalculatorModel {

    // Time granularity constants

    public static String DAYS = "'%Y-%m-%d'";

    public static String WEEKS = "'%Y-%W'";

    public static String MONTHS = "'%Y-%m'";

    public static String YEARS = "'%Y'";


    // Metrics query constants

    public static String IMPRESSIONS =
            "SELECT strftime(#time, date) AS time_granularity, "
            + "COUNT(*) AS impression "
            + "FROM impressions "
            + "GROUP BY time_granularity "
            + "ORDER BY time_granularity;";

    public static String CLICKS =
            "SELECT strftime(#time, date) AS time_granularity, "
            + "COUNT(*) AS click "
            + "FROM click "
            + "GROUP BY time_granularity "
            + "ORDER BY time_granularity;";

    public static String UNIQUES =
            "SELECT strftime(#time, date) AS time_granularity, "
            + "COUNT(DISTINCT id) AS click "
            + "FROM click "
            + "GROUP BY time_granularity "
            + "ORDER BY time_granularity;";

    public static String BOUNCE_BY_PAGE =
            "SELECT strftime(#time, entry_date) AS time_granularity, "
            + "COUNT(*) AS bounce "
            + "FROM server_logs "
            + "WHERE pages_viewed = 1 "
            + "GROUP BY time_granularity "
            + "ORDER BY time_granularity;";

    public static String BOUNCE_BY_TIME =
            "SELECT strftime(#time, entry_date) AS time_granularity,"
            + "COUNT(CASE WHEN (strftime('%s', exit_date) - strftime('%s', entry_date)) <= 2 THEN 1 END) AS bounce "
            + "FROM server_logs "
            + "GROUP BY time_granularity "
            + "ORDER BY time_granularity;";

    public static String CONVERSIONS =
            "SELECT strftime(#time, entry_date) AS time_granularity, "
            + "COUNT(*) AS conversions "
            + "FROM server_logs "
            + "WHERE conversion = 'Yes' "
            + "GROUP BY time_granularity "
            + "ORDER BY time_granularity;";

    public static String COST =
            "SELECT strftime(#time, date) AS time_granularity, "
            + "SUM(click_cost) "
            + "FROM click "
            + "GROUP BY time_granularity "
            + "ORDER BY time_granularity;";

    public static String CTR = "";

    public static String CPA = "";

    public static String CPC = "";

    public static String CPM = "";

    public static String BOUNCE_RATE_BY_PAGES = "";

    public static String BOUNCE_RATE_BY_TIME = "";

    private final Connection connection;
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
        String sqlStatement = "SELECT COUNT(*) FROM server_logs WHERE pages_viewed = 1";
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
        String sqlStatement = "SELECT COUNT(CASE WHEN (strftime('%s', exit_date) - strftime('%s', entry_date)) <= 2 THEN 1 END) AS bounce FROM server_logs ";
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

    public int calculateConversions() {
        String sqlStatement = "SELECT COUNT(*) FROM server_logs WHERE conversion = 'Yes'";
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

    /*public ArrayList<Double> impressionInterval(){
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
    }*/

    public ArrayList<Pair<String,Double>> getMetricsOverTime(String timeGranularity, String metric) {
        String sqlStatement = metric.replaceAll("#time", timeGranularity);
        ArrayList<Pair<String,Double>> results = new ArrayList<>();
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);

            while (rs.next()){
                results.add(new Pair<>(rs.getString(1), Double.parseDouble(rs.getString(2))));
            }
            return results;

        }
        catch (SQLException e){
            logger.error("SQL Exception");
        }
        return results;
    }

    public static void main(String[] args) {
        DatabaseModel dm = new DatabaseModel();
        MetricsCalculatorModel mc = new MetricsCalculatorModel(dm.getConnection());
        ArrayList<Pair<String, Double>> results = mc.getMetricsOverTime(MetricsCalculatorModel.WEEKS, MetricsCalculatorModel.COST);
        for (Pair<String, Double> pair : results) {
            System.out.println(pair.toString());
        }

    }
}
