package comp2211_coursework;


import comp2211_coursework.model.DatabaseModel;
import comp2211_coursework.view.ChartScene;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.xml.crypto.Data;
import java.sql.Connection;
import java.sql.SQLException;

public class LoginController {

    private static final Logger logger = LogManager.getLogger(LoginController.class);
    DatabaseModel databaseModel;
    Connection connection;

    public LoginController() {
        logger.info("Setting up login controller");
        databaseModel = new DatabaseModel();
        connection = databaseModel.getConnection();
    }

    public boolean addNewUser(String username, String password) {
        logger.info("Adding new user");
        return databaseModel.addUser(username, password);
    }

    public boolean validateUser(String username, String password) {
        return databaseModel.validateUser(username, password);
    }

    public void clearConnection() {
        try {
            connection.close();
        } catch (SQLException e) {
            logger.error("Failed to clear connection");
        }
    }
}
