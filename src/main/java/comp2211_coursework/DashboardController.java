package comp2211_coursework;

import comp2211_coursework.model.DatabaseModel;
import comp2211_coursework.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardController extends Controller{
    private static final Logger logger = LogManager.getLogger(DashboardController.class);
    DatabaseModel databaseModel;
    Connection connection;
    public DashboardController() {
        logger.info("Setting up Dashboard Controller");
        databaseModel = new DatabaseModel();
        connection = databaseModel.getConnection();
    }
    public String getFilterConfiguration() {
        int userId = getUserId();
        if (userId < 0) {
            logger.warn("No valid user logged in.");
            return null;
        }
        String query = "SELECT configuration FROM saved_filters WHERE user_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                return rs.getString("configuration");
            } else {
                logger.info("No saved filter configuration for user id: " + userId);
            }
        } catch (SQLException e) {
            logger.error("SQL Exception while retrieving filter configuration: " + e.getMessage(), e);
        }
        return null;
    }

    public int getUserId() {
        int userId = databaseModel.currentUser.getId();
        if (userId != 0) {
            return userId;
        } else {
            logger.warn("There is no user logged in");
            return -1;
        }
    }

    public boolean saveFilterConfiguration(String config) {
        int userId = getUserId();
        if(userId < 0) {
            logger.warn("no valid user logged in. CAnnot save filter configuration");
            return false;
        }
        return databaseModel.saveFilterConfig(userId, config);
    }
}
