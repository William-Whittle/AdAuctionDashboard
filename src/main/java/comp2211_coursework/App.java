package comp2211_coursework;

import javafx.application.Application;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
// import comp2211_coursework.ui.GameWindow;


public class App extends Application
{
    private static final Logger logger = LogManager.getLogger(App.class);

    public static void main( String[] args )
    {
        logger.info("Starting client");
        launch();
    }

    @Override
    public void start(Stage stage) throws Exception {

    }
}
