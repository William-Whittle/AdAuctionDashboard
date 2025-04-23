package comp2211_coursework.view;

/*

Image used as the Icon for this scene is from: https://www.iconduck.com/icons/298529/settings

*/

import comp2211_coursework.AdminController;
import comp2211_coursework.App;
import comp2211_coursework.CSSUpdater;
import comp2211_coursework.util.Session;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Popup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SettingsScene extends BaseScene{

  private static final Logger logger = LogManager.getLogger(SettingsScene.class);

  private CSSUpdater updater;

  private Button returnButton, updateUser, applyColour, applyFontSize;

  private TextField userId;

  private ComboBox<String> timeGranularityBox, bounceRegisteringBox;

  private ComboBox<Integer> fontSizeField;

  private ColorPicker colorPicker1, colorPicker2, colorPicker3;

  private boolean admin;

  private String username, bounce;

  private final AdminController adminController;

  private Popup removeSuccess, removeFail, promoteSuccess, promoteFail;

  private final Session session;

  public SettingsScene(ProgramWindow programWindow, Session session, String bounce){
    super(programWindow);
    this.session = session;
    this.bounce = bounce;
    this.admin = session.isAdmin();
    this.username = session.getUser().getUsername();
    this.adminController = new AdminController();
    this.updater = new CSSUpdater();
    logger.info("Setting up scene");
  }

  public void build() {
    logger.info("Building " + this.getClass().getName());

    root = new ScalarPane(programWindow.getWidth(), programWindow.getHeight());

    var screen = new BorderPane();
    screen.setMaxWidth(programWindow.getWidth());
    screen.setMaxHeight(programWindow.getHeight());
    screen.getStyleClass().add("screen");
    root.getChildren().add(screen);

    var title = new Label("Settings");
    title.getStyleClass().add("title");

    returnButton = new Button("X");
    returnButton.getStyleClass().add("button");

    var screenTop = new BorderPane();
    screenTop.setCenter(title);
    screenTop.setRight(returnButton);

    var label1 = new Label("Set Time Granularity");
    label1.getStyleClass().add("label");

    var label2 = new Label("Bounce Registering");
    label2.getStyleClass().add("label");

    var label3 = new Label("Font Size");
    label3.getStyleClass().add("label");

    var label4 = new Label("Colour Scheme");
    label4.getStyleClass().add("label");

    timeGranularityBox = new ComboBox<>();
    timeGranularityBox.getItems().addAll("Years", "Months", "Weeks", "Days", "Hours", "Minutes", "Seconds");
    timeGranularityBox.setValue("Years");
    timeGranularityBox.getStyleClass().add("combo-box");

    bounceRegisteringBox = new ComboBox<>();
    bounceRegisteringBox.getItems().addAll("Time", "Page", "Both");
    bounceRegisteringBox.setValue("Time");
    bounceRegisteringBox.getStyleClass().add("combo-box");

    fontSizeField = new ComboBox<>();
    fontSizeField.getItems().addAll(11, 12, 14, 16, 18, 20, 24);
    fontSizeField.setValue(updater.getTextSize());
    fontSizeField.getStyleClass().add("combo-box");

    colorPicker1 = new ColorPicker();
    colorPicker1.setMinHeight(programWindow.getHeight()/8.0);
    colorPicker1.setValue(Color.web(updater.getColour1()));

    colorPicker2 = new ColorPicker();
    colorPicker2.setMinHeight(programWindow.getHeight()/8.0);
    colorPicker2.setValue(Color.web(updater.getColour2()));

    colorPicker3 = new ColorPicker();
    colorPicker3.setMinHeight(programWindow.getHeight()/8.0);
    colorPicker3.setValue(Color.web(updater.getColour3()));

    applyColour = new Button("Apply");
    applyColour.getStyleClass().add("button");

    applyFontSize = new Button("Apply");
    applyFontSize.getStyleClass().add("button");

    var hBox = new HBox(20);
    hBox.setAlignment(Pos.CENTER);
    hBox.getChildren().addAll(colorPicker1, colorPicker2, colorPicker3, applyColour);

    var hBox1 = new HBox(20);
    hBox1.setAlignment(Pos.CENTER);
    hBox1.getChildren().addAll(fontSizeField, applyFontSize);

    var vBox = new VBox(20);
    vBox.setAlignment(Pos.CENTER);
    vBox.setMaxHeight(programWindow.getHeight()/1.1);
    vBox.getChildren().addAll(label1, timeGranularityBox, label2, bounceRegisteringBox, label3, hBox1, label4, hBox);

    var vBox1 = new VBox(10);
    vBox1.setAlignment(Pos.CENTER);

    if (admin) {
      userId = new TextField();
      userId.setPromptText("Enter Username");
      userId.setMaxWidth(programWindow.getWidth()/1.5);
      userId.getStyleClass().add("text-field");

      updateUser = new Button("Remove");
      updateUser.setMinWidth(programWindow.getWidth()/3.0);
      updateUser.setMinHeight(programWindow.getHeight()/12.0);
      updateUser.getStyleClass().add("button");

      vBox1.getChildren().addAll(userId, updateUser);
    }
    else {
      userId = new TextField();
      userId.setPromptText("Enter Company Code");
      userId.setMaxWidth(programWindow.getWidth()/1.5);
      userId.getStyleClass().add("text-field");

      updateUser = new Button("Verify");
      updateUser.setMinWidth(programWindow.getWidth()/3.0);
      updateUser.setMinHeight(programWindow.getHeight()/12.0);
      updateUser.getStyleClass().add("button");

      vBox1.getChildren().addAll(userId, updateUser);
    }

    var scrollPane = new ScrollPane();
    scrollPane.setContent(vBox);

    screen.setTop(screenTop);
    screen.setCenter(scrollPane);
    screen.setBottom(vBox1);

    removeSuccess = new Popup();
    removeSuccess.setAutoHide(true);
    removeSuccess.setX(programWindow.getWidth()/2.0);
    removeSuccess.setY(programWindow.getHeight()/2.0);
    removeSuccess.getContent().add(new Label("Remove Successful"));

    removeFail = new Popup();
    removeFail.setAutoHide(true);
    removeFail.setX(programWindow.getWidth()/2.0);
    removeFail.setY(programWindow.getHeight()/2.0);
    removeFail.getContent().add(new Label("Remove Fail"));

    promoteSuccess = new Popup();
    promoteSuccess.setAutoHide(true);
    promoteSuccess.setX(programWindow.getWidth()/2.0);
    promoteSuccess.setY(programWindow.getHeight()/2.0);
    promoteSuccess.getContent().add(new Label("Promotion Successful"));

    promoteFail = new Popup();
    promoteFail.setAutoHide(true);
    promoteFail.setX(programWindow.getWidth()/2.0);
    promoteFail.setY(programWindow.getHeight()/2.0);
    promoteFail.getContent().add(new Label("Promotion Fail"));

    initialiseButtonListeners();
  }

  public void initialise(){
    logger.info("Initialising " + this.getClass().getName());
    // Initialise all listeners here
  }

  public void initialiseButtonListeners(){
    returnButton.setOnAction(event -> programWindow.dashboardScene(session, bounce));

    updateUser.setOnAction(event -> {
      if (admin) {
        if (adminController.removeUser(userId.getText())) {
          removeSuccess.show(programWindow.getStage());
        } else {
          removeFail.show(programWindow.getStage());
        }
      } else {
        if (adminController.promoteUser(username)) {
          promoteSuccess.show(programWindow.getStage());
        } else {
          promoteSuccess.show(programWindow.getStage());
        }
      }
    });
    // Update the bounce measurement
    bounceRegisteringBox.setOnAction(event -> bounce = bounceRegisteringBox.getValue());

    applyColour.setOnAction(event -> {
      try {
        updater.updateColours(colorPicker1.getValue(), colorPicker2.getValue(), colorPicker3.getValue());
        reloadPage();
      }
      catch (Exception e){
        e.printStackTrace();
        logger.error("Error: " + e);
      }
    });

    applyFontSize.setOnAction(event -> {
      Platform.runLater(() -> {
        try {
          updater.updateTextSize(fontSizeField.getValue());
          reloadPage();
        }
        catch (Exception e){
          logger.error("Error: " + e);
        }
      });
    });
  }

  public void reloadPage(){
    System.out.println();
    programWindow.settingsScene(session, bounce);
  }

  /*todo:
     - everytime the css file is updated, write the new contents into a new file (can use the name + a counter)
     - update the way new screens are loaded to include the filename for the css file
     - set the css file in the initialisation method of the scenes
     - remove unused files when updating the incremented css file
     - call the getStyleSheets().clear() method just before switching scene

     (Didn't seem to work but could have been coded awfully)
   */
}
