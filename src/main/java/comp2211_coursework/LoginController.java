package comp2211_coursework;


import comp2211_coursework.model.DatabaseModel;
import comp2211_coursework.model.User;
import comp2211_coursework.util.Session;
import comp2211_coursework.util.SessionHandler;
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
        databaseModel = DatabaseModel.getInstance();
        connection = databaseModel.getConnection();
    }

    public boolean addNewUser(String username, String password) {
        logger.info("Adding new user");
        return databaseModel.addUser(username, password);
    }

    public Session validateUser(String username, String password) {
        if(databaseModel.validateUser(username, password)){
            return new Session(databaseModel.currentUser);
        } else {
            return null;
        }
    }
/*
    public void clearConnection() {
        try {
            connection.close();
        } catch (SQLException e) {
            logger.error("Failed to clear connection");
        }
    }

 */
}
