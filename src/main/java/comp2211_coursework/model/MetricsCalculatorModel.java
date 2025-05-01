package comp2211_coursework.model;

import java.util.ArrayList;

import javafx.util.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.util.StringBuilders;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

public class MetricsCalculatorModel {
    /**
     * time granularity constants held here for ease and clarity of code
     */
    public static String ALL = "all";
    public static String DAYS = "'%Y-%m-%d'";

    public static String WEEKS = "'%Y-%W'";

    public static String MONTHS = "'%Y-%m'";

    public static String YEARS = "'%Y'";

    public static String WEEKDAY = "'%w'";


    /**
     * These are metric query constants to be called whenever necessary for ease and clarity of code
     */
    public static String IMPRESSIONS =
            "SELECT strftime(#time, i.date) AS time_granularity, "
            + "COUNT(*) AS impression, "
            + "i.date AS time_stamp "
            + "FROM impressions i "
            + "WHERE i.campaign_id=#campaign #filters";

    public static String CLICKS =
            "SELECT strftime(#time, c.date) AS time_granularity, "
            + "COUNT(*) AS click, "
            + "c.date AS time_stamp "
            + "FROM click c "
            + "INNER JOIN impressions i ON c.id = i.id "
            + "WHERE c.campaign_id=#campaign #filters";

    public static String UNIQUES =
            "SELECT strftime(#time, c.date) AS time_granularity, "
            + "COUNT(DISTINCT c.id) AS unique_click, "
            + "c.date AS time_stamp "
            + "FROM click c "
            + "INNER JOIN impressions i ON c.id = i.id "
            + "WHERE c.campaign_id=#campaign #filters";

    public static String BOUNCE_BY_PAGE =
            "SELECT strftime(#time, sl.entry_date) AS time_granularity, "
            + "COUNT(*) AS bounce, "
            + "sl.entry_date AS time_stamp "
            + "FROM server_logs sl "
            + "INNER JOIN impressions i ON sl.id = i.id "
            + "WHERE sl.campaign_id=#campaign AND sl.pages_viewed = 1 #filters";

    public static String BOUNCE_BY_TIME =
            "SELECT strftime(#time, sl.entry_date) AS time_granularity,"
            + "COUNT(CASE WHEN (strftime('%s', sl.exit_date) - strftime('%s', sl.entry_date)) <= 2 THEN 1 END) AS bounce, "
            + "sl.entry_date AS time_stamp "
            + "FROM server_logs sl "
            + "INNER JOIN impressions i ON sl.id = i.id "
            + "WHERE sl.campaign_id=#campaign #filters";

    public static String CONVERSIONS =
            "SELECT strftime(#time, sl.entry_date) AS time_granularity, "
            + "COUNT(*) AS conversions, "
            + "sl.entry_date AS time_stamp "
            + "FROM server_logs sl "
            + "INNER JOIN impressions i ON sl.id = i.id "
            + "WHERE sl.campaign_id=#campaign AND sl.conversion = 'Yes' #filters";

    public static String COST =
            "SELECT strftime(#time, c.date) AS time_granularity, "
            + "SUM(c.click_cost), "
            + "c.date AS time_stamp "
            + "FROM click c "
            + "INNER JOIN impressions i ON c.id = i.id "
            + "WHERE c.campaign_id=#campaign #filters";

    public static String CTR =
            "SELECT strftime(#time, c.date) AS time_granularity, "
            + "COUNT(*) * 1.0 / (SELECT COUNT(*) FROM impressions i WHERE strftime(#time, i.date) = strftime(#time, c.date)) AS ctr, "
            + "c.date AS time_stamp "
            + "FROM click c "
            + "INNER JOIN impressions i ON c.id = i.id "
            + "WHERE c.campaign_id=#campaign #filters";

    public static String CPA =
            "SELECT strftime(#time, c.date) AS time_granularity, "
            + "SUM(c.click_cost) * 1.0 / COUNT(CASE WHEN sl.conversion = 'Yes' THEN 1 END), "
            + "c.date AS time_stamp "
            + "FROM click c "
            + "INNER JOIN impressions i ON c.id = i.id "
            + "INNER JOIN server_logs sl ON c.id = sl.id AND c.date = sl.entry_date "
            + "WHERE c.campaign_id=#campaign #filters";

    public static String CPC =
            "SELECT strftime(#time, c.date) AS time_granularity, "
            + "SUM(c.click_cost) * 1.0 / COUNT(*), "
            + "c.date AS time_stamp "
            + "FROM click c "
            + "INNER JOIN impressions i ON c.id = i.id "
            + "WHERE c.campaign_id=#campaign #filters";

    public static String CPM =
            "SELECT strftime(#time, i.date) AS time_granularity, "
            + "SUM(i.impression_cost) * 0.001 AS cpm, "
            + "i.date AS time_stamp "
            + "FROM impressions i "
            + "WHERE i.campaign_id=#campaign #filters";

    public static String BOUNCE_RATE_BY_PAGES =
            "SELECT strftime(#time, sl.entry_date) AS time_granularity, "
            + "COUNT(CASE WHEN sl.pages_viewed = 1 THEN 1 END) * 1.0 / COUNT(*) AS bounce_rate, "
            + "sl.entry_date AS time_stamp "
            + "FROM server_logs sl "
            + "INNER JOIN impressions i ON sl.id = i.id "
            + "WHERE sl.campaign_id=#campaign #filters";

    public static String BOUNCE_RATE_BY_TIME =
            "SELECT strftime(#time, sl.entry_date) AS time_granularity,"
            + "COUNT(CASE WHEN (strftime('%s', sl.exit_date) - strftime('%s', sl.entry_date)) <= 2 THEN 1 END) * 1.0 / COUNT(*) AS bounce_rate, "
            + "sl.entry_date AS time_stamp "
            + "FROM server_logs sl "
            + "INNER JOIN impressions i ON sl.id = i.id "
            + "WHERE sl.campaign_id=#campaign #filters";

    private final Connection connection;
    private static final Logger logger = LogManager.getLogger(MetricsCalculatorModel.class);

    /**
     * constructor for initalisation of the connection.
     * @param connection
     */
    public MetricsCalculatorModel(Connection connection) {
        this.connection = connection;
    }

    /**
     * this gets the all the campaigns from the campaign table to be displayed for something
     * @return a hashmap of all the campaigns with their unique ids
     */
    public HashMap<String, Integer> getCampaigns() {
        HashMap<String, Integer> campaigns = new HashMap<>();
        String sqlStatement = "SELECT DISTINCT name, id FROM campaigns";
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            while (rs.next()) {
                campaigns.put(rs.getString(1), rs.getInt(2));
            }
        } catch (Exception e) {
            logger.error(e);
        }
        return campaigns;
    }

    /**
     * this method gets all the base sql queries added for clarity and ease of use
     * @param metric
     * @return
     */
    private String getBaseSql(String metric) {
        switch (metric) {
            case "impressions":
                return MetricsCalculatorModel.IMPRESSIONS;
            case "clicks":
                return MetricsCalculatorModel.CLICKS;
            case "uniques":
                return MetricsCalculatorModel.UNIQUES;
            case "bouncesByPage":
                return MetricsCalculatorModel.BOUNCE_BY_PAGE;
            case "bouncesByTime":
                return MetricsCalculatorModel.BOUNCE_BY_TIME;
            case "conversions":
                return MetricsCalculatorModel.CONVERSIONS;
            case "cost":
                return MetricsCalculatorModel.COST;
            case "ctr":
                return MetricsCalculatorModel.CTR;
            case "cpa":
                return MetricsCalculatorModel.CPA;
            case "cpc":
                return MetricsCalculatorModel.CPC;
            case "cpm":
                return MetricsCalculatorModel.CPM;
            case "bounceRateByPage":
                return MetricsCalculatorModel.BOUNCE_RATE_BY_PAGES;
            case "bounceRateByTime":
                return MetricsCalculatorModel.BOUNCE_RATE_BY_TIME;
        }
        return "";
    }

    /**
     * this will take a list of filters and turns them into SQL conditions that can be used later
     * @param filters
     * @return
     */
    private String parseFilters(ArrayList<Filter> filters) {
        StringBuilder sql = new StringBuilder();
        ArrayList<Filter> startDate = new ArrayList<>();
        ArrayList<Filter> endDate = new ArrayList<>();
        ArrayList<Filter> gender = new ArrayList<>();
        ArrayList<Filter> age = new ArrayList<>();
        ArrayList<Filter> income = new ArrayList<>();
        ArrayList<Filter> context = new ArrayList<>();
        for (Filter filter : filters) {
            switch (filter.getFilterType()) {
                case "date_start":
                    startDate.add(filter);
                    break;
                case "date_end":
                    endDate.add(filter);
                    break;
                case "gender":
                    gender.add(filter);
                    break;
                case "age":
                    age.add(filter);
                    break;
                case "income":
                    income.add(filter);
                    break;
                case "context":
                    context.add(filter);
                    break;
            }
        }

        if (!startDate.isEmpty()) {
            sql.append("AND time_stamp >= '").append(startDate.get(0).getFilterValue()).append("' ");
        }
        if (!endDate.isEmpty()) {
            sql.append("AND time_stamp <= '").append(endDate.get(0).getFilterValue()).append("' ");
        }
        if (!gender.isEmpty()) {
            sql.append("AND (i.gender = '").append(gender.get(0).getFilterValue()).append("'");
            for (int i = 1; i < gender.size(); i++) {
                sql.append(" OR i.gender = '").append(gender.get(i).getFilterValue()).append("'");
            }
            sql.append(") ");
        }
        if (!age.isEmpty()) {
            sql.append("AND (i.age_group = '").append(age.get(0).getFilterValue()).append("'");
            for (int i = 1; i < age.size(); i++) {
                sql.append(" OR i.age_group = '").append(age.get(i).getFilterValue()).append("'");
            }
            sql.append(") ");
        }
        if (!income.isEmpty()) {
            sql.append("AND (i.income = '").append(income.get(0).getFilterValue()).append("'");
            for (int i = 1; i < income.size(); i++) {
                sql.append(" OR i.income = '").append(income.get(i).getFilterValue()).append("'");
            }
            sql.append(") ");
        }
        if (!context.isEmpty()) {
            sql.append("AND (i.context = '").append(context.get(0).getFilterValue()).append("'");
            for (int i = 1; i < context.size(); i++) {
                sql.append(" OR i.context = '").append(context.get(i).getFilterValue()).append("'");
            }
            sql.append(") ");
        }
        return sql.toString();
    }

    /**
     * builds and runs a time-series query for a given metric, scope, time granuality and set of filters.
     * @param timeGranularity
     * @param metric
     * @param filters
     * @param campaign
     * @return the result is a time series metric scope that gets inteded data given the filter over a certain time period
     */
    public ArrayList<Pair<String,Double>> getFilteredMetricsOverTime(String timeGranularity, String metric, ArrayList<Filter> filters, Integer campaign) {
        String sqlStatement = getBaseSql(metric).replaceAll("#time", timeGranularity).replace("#filters", parseFilters(filters)).replace("#campaign", campaign.toString());
        if (!timeGranularity.equals(MetricsCalculatorModel.ALL)) {
            sqlStatement = sqlStatement + "GROUP BY time_granularity ORDER BY time_granularity;";
        } else {
            sqlStatement = sqlStatement.replaceAll("strftime.*AS time_granularity,|WHERE strftime.*date\\)","") + ";";
        }
        ArrayList<Pair<String,Double>> results = new ArrayList<>();
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            if (timeGranularity.equals(MetricsCalculatorModel.ALL) && rs.next()) {
                results.add(new Pair<>("all", Double.parseDouble(rs.getString(1))));
                return results;
            }
            while (rs.next()){

                results.add(new Pair<>(rs.getString(1), Double.parseDouble(rs.getString(2))));
            }
            return results;

        }
        catch (SQLException | NullPointerException e) {
            logger.error("SQL Exception");
            results.add(new Pair<>("Database Empty", 0.0));
            return results;
        }
    }

    /**
     * this gets the
     * @param metric
     * @param filters
     * @param campaign
     * @return
     */
    public ArrayList<Pair<Integer,Double>> getFilteredDayOfTheWeek(String metric, ArrayList<Filter> filters, Integer campaign) {
        String sqlStatement = getBaseSql(metric).replaceAll("#time", MetricsCalculatorModel.WEEKDAY).replace("#filters", parseFilters(filters)).concat("GROUP BY time_granularity ORDER BY time_granularity;").replace("#campaign", campaign.toString());

        ArrayList<Pair<Integer,Double>> results = new ArrayList<>();
        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);

            while (rs.next()){

                results.add(new Pair<>(rs.getInt(1), Double.parseDouble(rs.getString(2))));
            }
            return results;

        }
        catch (SQLException | NullPointerException e) {

            logger.error("SQL Exception");
            results.add(new Pair<>(-1, 0.0));
            return results;
        }
    }

    /**
     * it queries the database for a metric and campaign with some filter and then groups and orders the result by day of the week
     * @param campaign
     * @return a list of pairs what hold the day, value
     */
    public ArrayList<Pair<String, Integer>> getClickDistribution(Integer campaign) {
        ArrayList<Pair<String, Integer>> distribution = new ArrayList<>();

        String sqlStatement = "SELECT FLOOR(click_cost) AS cost, "
                + "COUNT(*) "
                + "FROM click "
                + "WHERE click.campaign_id=" + campaign + " "
                + "GROUP BY cost "
                + "ORDER BY cost;";

        try {
            ResultSet rs = connection.createStatement().executeQuery(sqlStatement);
            int prev = -1;
            while (rs.next()){

                while (prev + 1 != rs.getInt(1)) {
                    prev++;
                    distribution.add(new Pair<>(prev + "-" + (prev + 1), 0));
                }
                prev++;
                distribution.add(new Pair<>(rs.getInt(1) + "-" + (rs.getInt(1) + 1),rs.getInt(2)));
            }
            return distribution;

        }
        catch (SQLException | NullPointerException e) {

            logger.error("SQL Exception");
            distribution.add(new Pair<>("SQL Error", 0));
            return distribution;
        }

    }

}


