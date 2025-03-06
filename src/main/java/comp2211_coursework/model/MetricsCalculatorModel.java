package comp2211_coursework.model;

import comp2211_coursework.Controller;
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
        String sqlStatement = "SELECT COUNT(*) FROM clicks";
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
        String sqlStatement = "SELECT COUNT(DISTINCT users) FROM clicks";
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

}
