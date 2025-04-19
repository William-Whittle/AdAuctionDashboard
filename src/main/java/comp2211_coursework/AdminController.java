package comp2211_coursework;

import comp2211_coursework.model.DatabaseModel;
import java.sql.Connection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AdminController {
  private static final Logger logger = LogManager.getLogger(AdminController.class);
  private DatabaseModel databaseModel;
  private Connection connection;

  public AdminController(){
    logger.info("Setting up admin controller");
    databaseModel = DatabaseModel.getInstance();
    connection = databaseModel.getConnection();
  }

  public boolean removeUser(String username){
    return databaseModel.removeUser(username);
  }

  public boolean promoteUser(String username){
    return databaseModel.promoteToAdmin(username);
  }
}
