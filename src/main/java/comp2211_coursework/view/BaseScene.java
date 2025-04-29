package comp2211_coursework.view;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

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
        this.scene.getStylesheets().clear();
        Path source = Paths.get("src/main/resources/Style/Screen.css");
        Path temp = Paths.get("src/main/resources/Style/temp-style-" + System.currentTimeMillis() + ".css");
        temp.toFile().deleteOnExit();
        try {
            Files.copy(source, temp, StandardCopyOption.REPLACE_EXISTING);
            String css = temp.toUri().toString();
            scene.getStylesheets().add(css);
            scene.getRoot().applyCss();
            scene.getRoot().layout();
        } catch (Exception e) {

        }

    }

    public Scene getScene() {
        return this.scene;
    }

    public abstract void build();
    public abstract void initialise();
}
