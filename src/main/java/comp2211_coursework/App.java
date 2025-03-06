package comp2211_coursework;

import comp2211_coursework.model.DatabaseModel;
import comp2211_coursework.model.MetricsCalculatorModel;
import comp2211_coursework.view.ProgramWindow;
import comp2211_coursework.view.StartScene;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class App extends Application
{
    private static final Logger logger = LogManager.getLogger(App.class);
    private static App instance;
    private Stage stage;

    public static void main( String[] args )
    {
        logger.info("Starting client");
        DatabaseModel databaseModel = new DatabaseModel();
        MetricsCalculatorModel metricsCalculatorModel = new MetricsCalculatorModel(databaseModel.getConnection());
        System.out.println(metricsCalculatorModel.calculateImpressions());
        launch();
        //Controller controller = new Controller();
        //controller.parseImpression("C:\\Users\\user\\Desktop\\comp2211_cw\\impression_log.csv");
    }

    @Override
    public void start(Stage stage) throws Exception {
        instance = this;
        this.stage = stage;

        stage.setTitle("Program");
        /*
        String javaVersion = System.getProperty("java.version");
        String javafxVersion = System.getProperty("javafx.version");
        Label l = new Label("Hello, JavaFX " + javafxVersion + ", running on Java " + javaVersion + ".");
        Scene scene = new Scene(new StackPane(l), 640, 480);
        stage.setScene(scene);
        */

        var programWindow = new ProgramWindow(stage, 640, 480);

        stage.show();
    }

    public static App getInstance(){
        return instance;
    }

    public void shutdown() {
        logger.info("Shutting down");
        System.exit(0);
    }
}
