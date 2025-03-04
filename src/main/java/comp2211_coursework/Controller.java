package comp2211_coursework;
import comp2211_coursework.model.DatabaseModel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Controller {
    private static final Logger logger = LogManager.getLogger(Controller.class);

    private final DatabaseModel databaseModel;
    private final Connection connection;

    public Controller() {
        this.databaseModel = new DatabaseModel();
        this.connection = databaseModel.getConnection();
    }

    public void parseImpression(String path) {
        String sqlStatement = "";
        try {
            BufferedReader lineReader = new BufferedReader(new FileReader(path));
            PreparedStatement statement = connection.prepareStatement(sqlStatement);

            String line = lineReader.readLine();
            while (line != null) {
                String[] fields = line.split(",");

                statement.setString(1, fields[0]);                // date
                statement.setInt(2, Integer.parseInt(fields[1])); // id
                statement.setString(3, fields[2]);                // gender
                statement.setString(4, fields[3]);                // age group
                statement.setString(5, fields[4]);                // income
                statement.setString(6, fields[5]);                // context
                statement.setInt(7, Integer.parseInt(fields[6])); // impression cost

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

    public void parseClick(String path) {
        String sqlStatement = "";
        try {
            BufferedReader lineReader = new BufferedReader(new FileReader(path));
            PreparedStatement statement = connection.prepareStatement(sqlStatement);

            String line = lineReader.readLine();
            while (line != null) {
                String[] fields = line.split(",");

                statement.setString(1, fields[0]);                // date
                statement.setInt(2, Integer.parseInt(fields[1])); // id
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
    public void parseServer(String path) {
        String sqlStatement = "";
        try {
            BufferedReader lineReader = new BufferedReader(new FileReader(path));
            PreparedStatement statement = connection.prepareStatement(sqlStatement);

            String line = lineReader.readLine();
            while (line != null) {
                String[] fields = line.split(",");

                statement.setString(1, fields[0]);                // entry date
                statement.setInt(2, Integer.parseInt(fields[1])); // id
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
}
