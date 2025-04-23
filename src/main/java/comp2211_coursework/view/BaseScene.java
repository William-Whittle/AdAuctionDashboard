package comp2211_coursework.view;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

public abstract class BaseScene {

    protected ProgramWindow programWindow;
    protected StackPane root;
    protected Scene scene;

    public BaseScene (ProgramWindow programWindow) {
        this.programWindow = programWindow;
        this.root = new StackPane();
    }

    public void setScene() {
        Scene previous = programWindow.getScene();
        this.scene = new Scene(root, previous.getWidth(), previous.getHeight(), Color.BLACK);
        this.scene.getStylesheets().add(getClass().getResource("/Style/Screen.css").toExternalForm());
    }

    public Scene getScene() {
        return this.scene;
    }

    public abstract void build();
    public abstract void initialise();
}
