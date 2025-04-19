package comp2211_coursework.view;

import comp2211_coursework.LoginController;
import comp2211_coursework.model.DatabaseModel;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StartScene extends BaseScene{

    private static final Logger logger = LogManager.getLogger(StartScene.class);

    private Button closeButton, signUpButton, logInButton;

    private boolean admin;
    public StartScene(ProgramWindow programWindow, boolean admin){
        super(programWindow);
        this.admin = admin;
        logger.info("Setting up scene");
    }

    public void build(){
        logger.info("Building " + this.getClass().getName());

        root = new ScalarPane(programWindow.getWidth(), programWindow.getHeight());

        var screen = new BorderPane();
        screen.setMaxWidth(programWindow.getWidth());
        screen.setMaxHeight(programWindow.getHeight());
        screen.getStyleClass().add("screen");
        root.getChildren().add(screen);

        var title = new Label("Start Screen");
        title.getStyleClass().add("title");

        var vBox = new VBox(10);
        vBox.setAlignment(Pos.CENTER);
        vBox.getChildren().add(title);

        closeButton = new Button("X");
        closeButton.getStyleClass().add("button");

        var screenTop = new BorderPane();
        screenTop.setCenter(vBox);
        screenTop.setRight(closeButton);

        signUpButton = new Button("Sign Up");
        signUpButton.setMinWidth(programWindow.getWidth()/3.0);
        signUpButton.setMinHeight(programWindow.getHeight()/12.0);
        signUpButton.getStyleClass().add("button");

        logInButton = new Button("Log In");
        logInButton.setMinWidth(programWindow.getWidth()/3.0);
        logInButton.setMinHeight(programWindow.getHeight()/12.0);
        logInButton.getStyleClass().add("button");

        var screenCenter = new VBox(30);
        screenCenter.setAlignment(Pos.CENTER);
        screenCenter.getChildren().addAll(signUpButton, logInButton);

        screen.setTop(screenTop);
        screen.setCenter(screenCenter);

        initialiseButtonListeners();
    }

    public void initialise() {
        logger.info("Initialising " + this.getClass().getName());
        // Initialise all listeners here
    }

    public void initialiseButtonListeners(){
        closeButton.setOnAction(event -> {
            DatabaseModel.getInstance().shutdown();
            System.exit(0);
        });

        signUpButton.setOnAction(event -> programWindow.signUpScene(admin));
        logInButton.setOnAction(event -> programWindow.logInScene(admin));
    }
}
