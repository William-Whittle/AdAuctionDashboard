package comp2211_coursework.view;

import javafx.scene.layout.BorderPane;
import javafx.scene.Scene;

public abstract class BaseScene {

    protected ProgramWindow programWindow;
    protected BorderPane root;
    protected Scene scene;

    /*public Scene setScene() {
        return new Scene();
    } */

    public void build() {
    }

    public void initialise() {
    }
}
