package comp2211_coursework;


import comp2211_coursework.model.DatabaseModel;
import comp2211_coursework.view.ChartScene;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.xml.crypto.Data;
import java.sql.Connection;

public class LoginController {

    private static final Logger logger = LogManager.getLogger(LoginController.class);
    DatabaseModel databaseModel;
    Connection connection;

    public LoginController() {
        databaseModel = new DatabaseModel();
        connection = databaseModel.getConnection();
        logger.info("Setting up login controller");
    }

    public void addNewUser(String username, String password) {
        logger.info("Adding new user");
        databaseModel.addUser(username, password);
    }

    public boolean validateUser(String username, String password) {
        databaseModel.validateUser(username, password);
        return true;
    }
}
