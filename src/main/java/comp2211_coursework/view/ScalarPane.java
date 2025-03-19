package comp2211_coursework.view;

import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ScalarPane extends StackPane {

  private static final Logger logger = LogManager.getLogger(ScalarPane.class);

  private int width, height;

  private double scalar = 1.0;

  private final boolean autoScale = true;

  public ScalarPane (int width, int height){
    super();
    this.width = width;
    this.height = height;

    setAlignment(Pos.TOP_LEFT);
  }

  protected void setScalar(double scalar) {
    this.scalar = scalar;
  }


  @Override
  public void layoutChildren(){
    super.layoutChildren();

    if(!autoScale) {
      return;
    }

    var scaleFactorWidth = getWidth()/width;
    var scaleFactorHeight = getHeight()/height;

    setScalar(Math.min(scaleFactorHeight, scaleFactorWidth));

    Scale scale = new Scale(scalar, scalar);

    var parentWidth = getWidth();
    var parentHeight = getHeight();

    var paddingLeft = (parentWidth - (width * scalar)) / 2.0;
    var paddingTop = (parentHeight - (height * scalar)) / 2.0;

    Translate translate = new Translate(paddingLeft, paddingTop);
    scale.setPivotX(0);
    scale.setPivotY(0);
    getTransforms().setAll(translate, scale);
  }
}
