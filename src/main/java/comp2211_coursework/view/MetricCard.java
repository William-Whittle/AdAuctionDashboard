package comp2211_coursework.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class MetricCard extends StackPane {

    private final String metric;
    private final Rectangle rectangle;
    private String value;

    Label valueLabel;

    public MetricCard(double width, String metric) {
        rectangle = new Rectangle(width, width * 2 / 3, new Color(1,1,1,1));
        this.metric = metric;
        this.value = "0";
        build();
    }

    private void build() {
        valueLabel = new Label(value);
        var vBox = new VBox();
        vBox.getChildren().addAll(new Label(metric), valueLabel);
        vBox.setAlignment(Pos.TOP_LEFT);
        this.getChildren().addAll(rectangle, vBox);
        setupHighlightWhenHovered();
    }

    public void setupHighlightWhenHovered() {

        this.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> highlightCard());

        this.addEventHandler(MouseEvent.MOUSE_EXITED, e -> unhighlightCard());
    }

    public void highlightCard() {
        rectangle.setFill(new Color(0,0,0,0.3));
    }

    public void unhighlightCard() {
        rectangle.setFill(new Color(1,1,1,1));
    }

    public void setValue(String value) {
        this.value = value;
        valueLabel.setText(value);
    }
}
