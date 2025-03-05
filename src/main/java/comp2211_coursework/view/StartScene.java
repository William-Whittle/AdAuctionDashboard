package comp2211_coursework.view;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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

        var title = new Label("Start Screen");
        title.getStyleClass().add("label");

        var closeButton = new Button("X");
        closeButton.getStyleClass().add("button");

        var screenTop = new BorderPane();
        screenTop.setCenter(title);
        screenTop.setRight(closeButton);

        var signUpButton = new Button("Sign Up");
        signUpButton.getStyleClass().add("button");

        var logInButton = new Button("Log In");
        logInButton.getStyleClass().add("button");

        var screenCenter = new BorderPane();
        screenCenter.setTop(signUpButton);
        screenCenter.setCenter(logInButton);

        screen.setTop(screenTop);
        screen.setCenter(screenCenter);
    }

    public void initialise() {
        logger.info("Initialising " + this.getClass().getName());
        // Initialise all listeners here
    }
}
