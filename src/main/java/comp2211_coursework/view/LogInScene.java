package comp2211_coursework.view;

import comp2211_coursework.LoginController;
import comp2211_coursework.model.User;
import comp2211_coursework.util.Session;
import comp2211_coursework.util.SessionHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Popup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class LogInScene extends BaseScene{

  private static final Logger logger = LogManager.getLogger(LogInScene.class);

  private final LoginController loginController;

  private TextField usernameField, passwordVisibleField;
  private PasswordField passwordField;
  private Button checkCredentialsButton, returnButton, toggleVisibilityButton;

  private Popup logInPopup;

  private boolean admin;
  private Image hideImage, viewImage;
  private ImageView eyeImageView;

  public LogInScene(ProgramWindow programWindow, boolean admin){
    super(programWindow);
    this.admin = admin;
    logger.info("Setting up scene");
    this.loginController = new LoginController();
  }

  public void build() {
    logger.info("Building " + this.getClass().getName());

    root = new ScalarPane(programWindow.getWidth(), programWindow.getHeight());

    var screen = new BorderPane();
    screen.setMaxWidth(programWindow.getWidth());
    screen.setMaxHeight(programWindow.getHeight());
    screen.getStyleClass().add("screen");
    root.getChildren().add(screen);

    var title = new Label("Log In");
    title.getStyleClass().add("title");

    var vBoxTitle = new VBox(10);
    vBoxTitle.setAlignment(Pos.CENTER);
    vBoxTitle.getChildren().add(title);

    returnButton = new Button("X");
    returnButton.getStyleClass().add("button");

    var screenTop = new BorderPane();
    screenTop.setCenter(vBoxTitle);
    screenTop.setRight(returnButton);

    var label1 = new Label("Username: ");
    label1.getStyleClass().add("label");

    var label2 = new Label("Password: ");
    label2.getStyleClass().add("label");

    usernameField = new TextField();
    usernameField.setPromptText("Enter Username");
    usernameField.setMaxWidth(programWindow.getWidth()/1.5);
    usernameField.getStyleClass().add("text-field");

    passwordField = new PasswordField();
    passwordField.setPromptText("Enter Password");
    passwordField.setMaxWidth(programWindow.getWidth()/1.5);
    passwordField.getStyleClass().add("text-field");

    passwordVisibleField = new TextField();
    passwordVisibleField.setPromptText("Enter Password");
    passwordVisibleField.setMaxWidth(programWindow.getWidth()/1.5);
    passwordVisibleField.getStyleClass().add("text-field");
    passwordVisibleField.setManaged(false);   //initially hidden
    passwordVisibleField.setVisible(false);

    hideImage = new Image("/Images/hide.png");
    viewImage = new Image("/Images/view.png");
    eyeImageView = new ImageView(hideImage);
    eyeImageView.setFitHeight(20);
    eyeImageView.setFitWidth(20);

    toggleVisibilityButton = new Button();
    toggleVisibilityButton.setGraphic(eyeImageView);
    toggleVisibilityButton.getStyleClass().add("button");
    toggleVisibilityButton.setMinWidth(30);
    toggleVisibilityButton.setMaxWidth(30);

    var passwordContainer = new StackPane();
    passwordContainer.getChildren().addAll(passwordField, passwordVisibleField);

    passwordField.setMaxWidth(Double.MAX_VALUE);
    passwordVisibleField.setMaxWidth(Double.MAX_VALUE);
    passwordContainer.setMaxWidth(Double.MAX_VALUE);
    HBox.setHgrow(passwordContainer, Priority.ALWAYS);

    var passwordBox = new HBox(5);     //OIIOIIOII LOOK AT THIS THE TEXTFIELD DOES NOT SCALE AND IS NOT THE SAME SIZE
    passwordBox.setAlignment(Pos.CENTER_LEFT);
    passwordBox.getChildren().addAll(passwordContainer, toggleVisibilityButton);
    HBox.setHgrow(passwordContainer, Priority.ALWAYS);

    var passwordBoxWrapper = new VBox(passwordBox);
    passwordBoxWrapper.setAlignment(Pos.CENTER);
    passwordBoxWrapper.setMaxWidth(programWindow.getWidth()/1.5);

    var vBox = new VBox(30);
    vBox.setAlignment(Pos.CENTER);
    vBox.getChildren().addAll(label1, usernameField, label2, passwordBoxWrapper);

    checkCredentialsButton = new Button("Check Credentials");
    checkCredentialsButton.setMinWidth(programWindow.getWidth()/3.0);
    checkCredentialsButton.setMinHeight(programWindow.getHeight()/12.0);
    checkCredentialsButton.getStyleClass().add("button");

    var screenBottom = new BorderPane();
    screenBottom.setCenter(checkCredentialsButton);

    screen.setTop(screenTop);
    screen.setCenter(vBox);
    screen.setBottom(screenBottom);

    logInPopup = new Popup();
    logInPopup.setAutoHide(false);
    logInPopup.setX(programWindow.getWidth()/2.0);
    logInPopup.setY(programWindow.getHeight()/2.0);
    logInPopup.getContent().add(new Label("Username or password is incorrect"));

    initialise();
  }

  public void initialise() {
    logger.info("Initialising " + this.getClass().getName());

    returnButton.setOnAction(event -> {
      logInPopup.hide();
      programWindow.startScene(false);
    });

    toggleVisibilityButton.setOnAction(event -> {
      if (passwordField.isVisible()) {
        passwordVisibleField.setText(passwordField.getText());
        passwordVisibleField.setVisible(true);
        passwordVisibleField.setManaged(true);
        passwordField.setVisible(false);
        passwordField.setManaged(false);
        eyeImageView.setImage(viewImage);
      } else {
        passwordField.setText(passwordVisibleField.getText());
        passwordField.setVisible(true);
        passwordField.setManaged(true);
        passwordVisibleField.setVisible(false);
        passwordVisibleField.setManaged(false);
        eyeImageView.setImage(hideImage);
      }
    });

    checkCredentialsButton.setOnAction(event -> {
      Session session = loginController.validateUser(usernameField.getText(), passwordField.getText());
      if (session != null) {
        SessionHandler.startSession(session.getUser());
        programWindow.dashboardScene(SessionHandler.getSession(),"page");
      } else {
        logInPopup.show(programWindow.getStage());

        new Thread(() -> {
          try {
            Thread.sleep(1500);
          } catch (InterruptedException ex) {
            ex.printStackTrace();
          }
          javafx.application.Platform.runLater(() -> logInPopup.hide());
        }).start();
      }
      usernameField.clear();
      passwordField.clear();
      passwordVisibleField.clear();
    });
  }

}
