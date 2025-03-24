package comp2211_coursework.view;

import comp2211_coursework.App;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ProgramWindow {
    private static final Logger logger = LogManager.getLogger(ProgramWindow.class);

    private int width;
    private int height;

    private Stage stage;

    private BaseScene currentScene;
    private Scene scene;
    public ProgramWindow(Stage stage, int width, int height) {
        this.width = width;
        this.height = height;

        this.stage = stage;

        //Setup window
        setupStage();

        //Setup default scene
        setupDefaultScene();

        startScene(false);
    }

    public void setupStage() {
        stage.setTitle("Program");
        stage.setMinWidth(width);
        stage.setMinHeight(height);
        stage.setOnCloseRequest(ev -> App.getInstance().shutdown());
    }


    public void loadScene(BaseScene newScene) {

        //Create the new scene and set it up
        newScene.build();
        currentScene = newScene;
        newScene.setScene();
        stage.setScene(newScene.getScene());

        //Initialise the scene when ready
        Platform.runLater(() -> currentScene.initialise());
    }

    public void setupDefaultScene() {
        this.scene = new Scene(new Pane(), width, height, Color.BLACK);
        stage.setScene(this.scene);
    }

    public void startScene(boolean admin) {
        loadScene(new StartScene(this, admin));
    }

    public void signUpScene(boolean admin) {
        loadScene(new SignUpScene(this, admin));
    }

    public void logInScene(boolean admin) {
        loadScene(new LogInScene(this, admin));
    }

    public void chartScene(boolean admin, String username, String bounce){
        loadScene(new ChartScene(this, admin, username, bounce));
    }

    public void settingsScene(boolean admin, String username, String bounce){
        loadScene(new SettingsScene(this, admin, username, bounce));
    }

    public void dashboardScene(boolean admin, String username, String bounce) {
        loadScene(new DashboardScene(this, admin, username, bounce));
    }

    public void setupTestScene() {
        var testScene =  new TestScene(this);
        loadScene(testScene);
        this.scene = testScene.getScene();
    }


    public Scene getScene() {
        return scene;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public Stage getStage() {
        return stage;
    }

}