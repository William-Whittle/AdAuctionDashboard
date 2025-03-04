package comp2211_coursework;

import comp2211_coursework.view.StartPage;
import javafx.application.Application;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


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
        stage.setTitle("Program");
        StartPage startPage = new StartPage(stage, 400, 400);
    }
}
