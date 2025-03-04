package comp2211_coursework.view;

import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StartPage {

    private static final Logger logger = LogManager.getLogger(StartPage.class);
    private final Stage stage;
    private Scene scene;
    private final int width;
    private final int height;

    public StartPage(Stage stage, int width, int height){
        this.stage = stage;
        this.width = width;
        this.height = height;

        logger.info("Setting up page");
        setupPage();
    }

    public void setupPage(){
        StackPane pane = new StackPane();
        scene = new Scene(pane, width, height);
        stage.setScene(scene);
    }
}
