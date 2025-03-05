package comp2211_coursework.view;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StartScene extends BaseScene{

    private static final Logger logger = LogManager.getLogger(StartScene.class);

    public StartScene(ProgramWindow programWindow){
        super(programWindow);
        logger.info("Setting up page");
    }

    public void build(){
        logger.info("Building " + this.getClass().getName());

        root = new StackPane();

        var screen = new BorderPane();
        screen.setMaxWidth(640);
        screen.setMaxHeight(480);
        screen.getStyleClass().add("start-screen");
        root.getChildren().add(screen);

        screen.setTop(new Label("Start Page"));
    }

    public void initialise() {
        logger.info("Initialising " + this.getClass().getName());
        // Initialise all listeners here
    }
}
