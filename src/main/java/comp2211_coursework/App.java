package comp2211_coursework;


import comp2211_coursework.view.ProgramWindow;
import javafx.application.Application;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class App extends Application
{
    private static final Logger logger = LogManager.getLogger(App.class);

    private final int width = 800;
    private final int height = 800;
    private static App instance;
    private Stage stage;

    public static void main( String[] args )
    {
        logger.info("Starting program");
        launch();
    }

    @Override
    public void start(Stage stage) throws Exception {
        instance = this;
        this.stage = stage;
        openProgramWindow();
    }

    public void openProgramWindow() {
        logger.info("Opening program window");
        ProgramWindow programWindow = new ProgramWindow(stage, width, height);
        stage.show();
    }

    public static App getInstance() {
        return instance;
    }

    public void shutdown() {
        logger.info("Shutting down");
        System.exit(0);
    }
}
