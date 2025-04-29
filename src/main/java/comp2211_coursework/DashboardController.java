package comp2211_coursework;

import comp2211_coursework.model.DatabaseModel;
import comp2211_coursework.model.User;
import comp2211_coursework.util.SessionHandler;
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
        databaseModel = DatabaseModel.getInstance();
        connection = databaseModel.getConnection();
    }
    public String loadFilterConfiguration() {
        int userId = SessionHandler.getSession().getUserId();
        return databaseModel.getSaveFilterConfig(userId);
    }
    public boolean saveFilterConfiguration(int userId, String config) {
        if(userId < 0) {
            logger.warn("no valid user logged in. CAnnot save filter configuration");
            return false;
        }
        return databaseModel.saveFilterConfig(userId, config);
    }
    public String getEmail(int userId) {
        return databaseModel.getEmailUsers(userId);
    }
    public boolean updateUserEmail(int userId, String email) {
        return databaseModel.updateEmail(userId, email);
    }
    public int addCampaign(String name) {
        return databaseModel.insertCampaign(name);
    }
}
