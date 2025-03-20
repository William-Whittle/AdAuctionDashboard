package comp2211_coursework;
import comp2211_coursework.model.DatabaseModel;
import java.sql.Statement;

import comp2211_coursework.model.Filter;
import comp2211_coursework.model.MetricsCalculatorModel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;

public class Controller {
    private static final Logger logger = LogManager.getLogger(Controller.class);

    private final DatabaseModel databaseModel;
    private final Connection connection;
    private final MetricsCalculatorModel metricsCalculatorModel;

    public Controller() {
        this.databaseModel = new DatabaseModel();
        this.connection = databaseModel.getConnection();
        this.metricsCalculatorModel = new MetricsCalculatorModel(connection);
    }

    public void parseImpression(String path) {
        String sqlStatement = "INSERT INTO impressions (date, id, gender, age_group, income, context, impression_cost) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            BufferedReader lineReader = new BufferedReader(new FileReader(path));
            PreparedStatement statement = connection.prepareStatement(sqlStatement);

            lineReader.readLine(); // skip header
            String line = lineReader.readLine();
            while (line != null) {
                String[] fields = line.split(",");

                statement.setString(1, fields[0]);                     // date
                statement.setLong(2, Long.parseLong(fields[1]));       // id
                statement.setString(3, fields[2]);                     // gender
                statement.setString(4, fields[3]);                     // age group
                statement.setString(5, fields[4]);                     // income
                statement.setString(6, fields[5]);                     // context
                statement.setDouble(7, Double.parseDouble(fields[6])); // impression cost

                statement.executeUpdate();

                logger.info("Line inserted successfully");
                line = lineReader.readLine();
            }


        } catch (FileNotFoundException e) {
            logger.error("Impression Log not found");
        } catch (SQLException e) {
            logger.error("SQL Exception");
        } catch (IOException e) {
            logger.error("IO Exception");
        }
    }
    /*
    public void retrieveImpressions(){
        String query = "SELECT * FROM impressions";
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(query)) {
            while (rs.next()) {
                String date = rs.getString("date");
                long id = rs.getInt("id");
                String gender = rs.getString("gender");
                String ageGroup = rs.getString("age_group");
                String income = rs.getString("income");
                String context = rs.getString("context");
                double impressionCost = rs.getInt("impression_cost");

                System.out.println(
                        "Date: " + date +
                        ", ID: " + id +
                        ", Gender: " + gender +
                        ", Age Group: " + ageGroup +
                        ", Income: " + income +
                        ", Context: " + context +
                        ", Impression Cost: " + impressionCost);
            }
            catch (SQLException e) {
                logger.error("SQL Exception during retrieval of Impressions table")
            }
        }
    }

     */
    public void parseClick(String path) {
        String sqlStatement = "INSERT INTO click (date, id, click_cost) VALUES (?, ?, ?)";
        try {
            BufferedReader lineReader = new BufferedReader(new FileReader(path));
            PreparedStatement statement = connection.prepareStatement(sqlStatement);

            lineReader.readLine(); // skip header
            String line = lineReader.readLine();
            while (line != null) {
                String[] fields = line.split(",");

                statement.setString(1, fields[0]);                // date
                statement.setLong(2, Long.parseLong(fields[1]));  // id
                statement.setInt(3, Integer.parseInt(fields[2])); // click cost
                statement.executeUpdate();

                logger.info("Line inserted successfully");

                line = lineReader.readLine();
            }

        } catch (FileNotFoundException e) {
            logger.error("Impression Log not found");
        } catch (SQLException e) {
            logger.error("SQL Exception");
        } catch (IOException e) {
            logger.error("IO Exception");
        }
    }
    /*
    public void retrieveClick(){
        String query = "SELECT * FROM click";
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(query)) {
            while (rs.next()) {
                String date = rs.getString("date");
                long id = rs.getInt("id");
                double clickCost = rs.getDouble("click_cost");

                System.out.println(
                                "Date: " + date +
                                ", ID: " + id +
                                ", Click cost: " + clickCost);
            }
            catch (SQLException e) {
                logger.error("SQL Exception during retrieval of Clicks table")
            }
        }
    }
     */
    public void parseServer(String path) {
        String sqlStatement = "INSERT INTO server_logs (entry_date, id, exit_date, pages_viewed, conversion) VALUES (?, ?, ?, ?, ?)";
        try {
            BufferedReader lineReader = new BufferedReader(new FileReader(path));
            PreparedStatement statement = connection.prepareStatement(sqlStatement);

            lineReader.readLine(); // skip header
            String line = lineReader.readLine();

            while (line != null) {
                String[] fields = line.split(",");

                statement.setString(1, fields[0]);                // entry date
                statement.setLong(2, Long.parseLong(fields[1]));  // id
                statement.setString(3, fields[2]);                // exit date
                statement.setInt(4, Integer.parseInt(fields[3])); // pages viewed
                statement.setString(5, fields[4]);                // conversion

                statement.executeUpdate();

                logger.info("Line inserted successfully");
                line = lineReader.readLine();
            }


        } catch (FileNotFoundException e) {
            logger.error("Impression Log not found");
        } catch (SQLException e) {
            logger.error("SQL Exception");
        } catch (IOException e) {
            logger.error("IO Exception");
        }
    }

    public int getImpressions() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "impressions", filters).get(0).getValue().intValue();
    }

    public int getClicks() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "clicks", filters).get(0).getValue().intValue();
    }

    public int getUniques() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "uniques", filters).get(0).getValue().intValue();
    }

    public int getBouncesByPage() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "bouncesByPage", filters).get(0).getValue().intValue();
    }

    public int getBouncesByTime() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "bouncesByTime", filters).get(0).getValue().intValue();
    }

    public int getConversions() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "conversions", filters).get(0).getValue().intValue();
    }

    public double getCost() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "cost", filters).get(0).getValue().intValue();
    }

    public double getCTR() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "ctr", filters).get(0).getValue().intValue();
    }

    public double getCPA() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "cpa", filters).get(0).getValue().intValue();
    }

    public double getCPC() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "cpc", filters).get(0).getValue().intValue();
    }

    public double getCPM() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "cpm", filters).get(0).getValue().intValue();
    }

    public double getBounceRateByPage() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "bounceRateByPage", filters).get(0).getValue().intValue();
    }

    public double getBounceRateByTime() {
        ArrayList<Filter> filters = new ArrayList<>();
        return metricsCalculatorModel.getFilteredMetricsOverTime(MetricsCalculatorModel.ALL, "bounceRateByTime", filters).get(0).getValue().intValue();
    }
}
