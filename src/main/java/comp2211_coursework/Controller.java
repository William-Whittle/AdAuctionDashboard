package comp2211_coursework;
import comp2211_coursework.model.DatabaseModel;
import java.sql.Statement;

import comp2211_coursework.model.Filter;
import comp2211_coursework.model.MetricsCalculatorModel;
import javafx.util.Pair;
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
import java.util.HashMap;

public class Controller {
    private static final Logger logger = LogManager.getLogger(Controller.class);

    private final DatabaseModel databaseModel;
    private final Connection connection;
    private final MetricsCalculatorModel metricsCalculatorModel;

    public Controller() {
        this.databaseModel = DatabaseModel.getInstance();
        this.connection = databaseModel.getConnection();
        this.metricsCalculatorModel = new MetricsCalculatorModel(connection);
    }

    public void parseImpression(String path, int campaignId) {
        String sqlStatement = "INSERT OR IGNORE INTO impressions (date, id, gender, age_group, income, context, impression_cost, campaign_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        int rowCount = 0;
        try (BufferedReader lineReader = new BufferedReader(new FileReader(path));
             PreparedStatement statement = connection.prepareStatement(sqlStatement)
        ){
            connection.setAutoCommit(false);
            lineReader.readLine(); // skip header
            String line;
            while ((line = lineReader.readLine()) != null) {
                String[] fields = line.split(",");

                statement.setString(1, fields[0]);                     // date
                statement.setLong(2, Long.parseLong(fields[1]));       // id
                statement.setString(3, fields[2]);                     // gender
                statement.setString(4, fields[3]);                     // age group
                statement.setString(5, fields[4]);                     // income
                statement.setString(6, fields[5]);                     // context
                statement.setDouble(7, Double.parseDouble(fields[6])); // impression cost
                statement.setInt(8, campaignId);                       // campaign id

                statement.addBatch(); //this is to queue and not execute yet
                rowCount++;

                if(rowCount % 5000 == 0) {      //this will commit every 5000 rows
                    statement.executeBatch();
                    connection.commit();
                    statement.clearBatch();
                }
            }
            statement.executeBatch();
            connection.commit();
            statement.clearBatch();
            logger.info("Added batches to the database successfully");

        } catch (FileNotFoundException e) {
            logger.error("Impression Log not found",e);
        } catch (SQLException e) {
            logger.error("SQL Exception whilst parsing impression log",e );
            try {
                connection.rollback();
            } catch (SQLException ex) {
                logger.error("Failed to rollback transaction", ex);
            }
        } catch (IOException e) {
            logger.error("IO Exception while reading impression log",e);
        } catch (Exception e) {
            logger.error("Unexpected error while parsing impression log", e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                logger.error("Failed to restore auto-commit", e);
            }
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
    public void parseClick(String path, int campaignId) {
        logger.info("Parsing click file: " + path);
        String sqlStatement = "INSERT OR IGNORE INTO click (date, id, click_cost, campaign_id) VALUES (?, ?, ?, ?)";
        int rowCount = 0;
        try (BufferedReader lineReader = new BufferedReader(new FileReader(path));
             PreparedStatement statement = connection.prepareStatement(sqlStatement)
        ){
            connection.setAutoCommit(false);
            lineReader.readLine(); // skip header
            String line;
            while ((line = lineReader.readLine()) != null) {
                String[] fields = line.split(",");

                statement.setString(1, fields[0]);                      // date
                statement.setLong(2, Long.parseLong(fields[1]));        // id
                statement.setDouble(3, Double.parseDouble(fields[2]));  // click cost
                statement.setInt(4,campaignId);                         //campaign id

                statement.addBatch();
                rowCount++;

                if(rowCount % 5000 == 0) {
                    statement.executeBatch();
                    connection.commit();
                    statement.clearBatch();
                }
            }
            statement.executeBatch();
            connection.commit();
            statement.clearBatch();
            logger.info("Added batches to the database successfully");

        } catch (FileNotFoundException e) {
            logger.error("Click Log not found",e);
        } catch (SQLException e) {
            logger.error("SQL Exception whilst parsing click log",e );
            try {
                connection.rollback();
            } catch (SQLException ex) {
                logger.error("Failed to rollback transaction", ex);
            }
        } catch (IOException e) {
            logger.error("IO Exception while reading click log",e);
        } catch (Exception e) {
            logger.error("Unexpected error while parsing click log", e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                logger.error("Failed to restore auto-commit", e);
            }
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
    public void parseServer(String path, int campaignId) {
        String sqlStatement = "INSERT OR IGNORE INTO server_logs (entry_date, id, exit_date, pages_viewed, conversion, campaign_id) VALUES (?, ?, ?, ?, ?, ?)";
        int rowCount = 0;
        try (BufferedReader lineReader = new BufferedReader(new FileReader(path));
             PreparedStatement statement = connection.prepareStatement(sqlStatement)
        ){
            connection.setAutoCommit(false);
            lineReader.readLine(); // skip header
            String line;
            while ((line = lineReader.readLine()) != null) {
                String[] fields = line.split(",");

                statement.setString(1, fields[0]);                // entry date
                statement.setLong(2, Long.parseLong(fields[1]));  // id
                statement.setString(3, fields[2]);                // exit date
                statement.setInt(4, Integer.parseInt(fields[3])); // pages viewed
                statement.setString(5, fields[4]);                // conversion
                statement.setInt(6, campaignId);                  //campaign id

                statement.addBatch();
                rowCount++;

                if(rowCount % 5000 == 0) {
                    statement.executeBatch();
                    connection.commit();
                    statement.clearBatch();
                }
            }
            statement.executeBatch();
            connection.commit();
            statement.clearBatch();
            logger.info("Added batches to the database successfully");

        } catch (FileNotFoundException e) {
            logger.error("Server Log not found",e);
        } catch (SQLException e) {
            logger.error("SQL Exception whilst parsing server log",e );
            try {
                connection.rollback();
            } catch (SQLException ex) {
                logger.error("Failed to rollback transaction", ex);
            }
        } catch (IOException e) {
            logger.error("IO Exception while reading server log",e);
        } catch (Exception e) {
            logger.error("Unexpected error while parsing server log", e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                logger.error("Failed to restore auto-commit", e);
            }
        }
    }

    private String getTimeGranularity(String granularity) {
        return switch (granularity) {
            case "All" -> MetricsCalculatorModel.ALL;
            case "Years" -> MetricsCalculatorModel.YEARS;
            case "Months" -> MetricsCalculatorModel.MONTHS;
            case "Weeks" -> MetricsCalculatorModel.WEEKS;
            case "Days" -> MetricsCalculatorModel.DAYS;
            default -> "";
        };
    }

    public HashMap<String, Integer> getCampaigns() {
        return metricsCalculatorModel.getCampaigns();
    }

    public ArrayList<Pair<String, Double>> getValuesOverTime(String metric, String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        return metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), metric, filters, campaign);
    }

    public int getImpressions(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "impressions", filters, campaign);
        return values.get(values.size() - 1).getValue().intValue();
    }

    public int getClicks(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "clicks", filters, campaign);
        return values.get(values.size() - 1).getValue().intValue();
    }

    public int getUniques(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "uniques", filters, campaign);
        return values.get(values.size() - 1).getValue().intValue();
    }

    public int getBouncesByPage(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "bouncesByPage", filters, campaign);
        return values.get(values.size() - 1).getValue().intValue();
    }

    public int getBouncesByTime(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "bouncesByTime", filters, campaign);
        return values.get(values.size() - 1).getValue().intValue();
    }

    public int getConversions(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "conversions", filters, campaign);
        return values.get(values.size() - 1).getValue().intValue();
    }

    public double getCost(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "cost", filters, campaign);
        return values.get(values.size() - 1).getValue();
    }

    public double getCTR(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "ctr", filters, campaign);
        return values.get(values.size() - 1).getValue();
    }

    public double getCPA(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "cpa", filters, campaign);
        return values.get(values.size() - 1).getValue();
    }

    public double getCPC(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "cpc", filters, campaign);
        return values.get(values.size() - 1).getValue();
    }

    public double getCPM(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "cpm", filters, campaign);
        return values.get(values.size() - 1).getValue();
    }

    public double getBounceRateByPage(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "bounceRateByPage", filters, campaign);
        return values.get(values.size() - 1).getValue();
    }

    public double getBounceRateByTime(String timeGranularity, ArrayList<Filter> filters, Integer campaign) {
        ArrayList<Pair<String, Double>> values = metricsCalculatorModel.getFilteredMetricsOverTime(getTimeGranularity(timeGranularity), "bounceRateByTime", filters, campaign);
        return values.get(values.size() - 1).getValue();
    }

    public ArrayList<Pair<String, Integer>> getCostDistribution(Integer campaign) {
        return metricsCalculatorModel.getClickDistribution(campaign);
    }

    public ArrayList<Pair<Integer, Double>> getDataPerDayOfTheWeek(String metric, ArrayList<Filter> filters, Integer campaign) {
        return metricsCalculatorModel.getFilteredDayOfTheWeek(getMetricString(metric), filters, campaign);
    }

    private String getMetricString(String metric) {
        return switch (metric) {
            case "Impressions" -> "impressions";
            case "Clicks" -> "clicks";
            case "Uniques" -> "uniques";
            case "Bouncespage" -> "bouncesByPage";
            case "Bouncestime" -> "bouncesByTime";
            case "Conversions" -> "conversions";
            case "Total Cost" -> "cost";
            case "CTR" -> "ctr";
            case "CPA" -> "cpa";
            case "CPC" -> "cpc";
            case "CPM" -> "cpm";
            case "Bounce Ratepage" -> "bounceRateByPage";
            case "Bounce Ratetime" -> "bounceRateByTime";
            default -> "";
        };
    }
}
