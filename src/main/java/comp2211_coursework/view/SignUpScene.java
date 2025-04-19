package comp2211_coursework.view;

import comp2211_coursework.LoginController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Popup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SignUpScene extends BaseScene{

  private static final Logger logger = LogManager.getLogger(SignUpScene.class);

  private final LoginController loginController;

  private TextField usernameField, passwordVisibleField;
  private PasswordField passwordField;

  private Button createAccountButton, returnButton, toggleVisibilityButton;

  private Popup successPopup, failPopup;
  private Image hideImage, viewImage;
  private ImageView eyeImageView;

  private boolean admin;

  public SignUpScene(ProgramWindow programWindow, boolean admin){
    super(programWindow);
    this.admin = admin;
    loginController = new LoginController();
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

    var title = new Label("Sign Up");
    title.getStyleClass().add("title");

    var titleBox = new VBox(10);
    titleBox.setAlignment(Pos.CENTER);
    titleBox.getChildren().add(title);

    returnButton = new Button("X");
    returnButton.getStyleClass().add("button");

    var screenTop = new BorderPane();
    screenTop.setCenter(titleBox);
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

    var passwordBox = new HBox(5);
    passwordBox.setAlignment(Pos.CENTER_LEFT);
    passwordBox.getChildren().addAll(passwordContainer, toggleVisibilityButton);
    HBox.setHgrow(passwordContainer, Priority.ALWAYS);

    var passwordBoxWrapper = new VBox(passwordBox);
    passwordBoxWrapper.setAlignment(Pos.CENTER);
    passwordBoxWrapper.setMaxWidth(programWindow.getWidth()/1.5);

    var vBox = new VBox(40);
    vBox.setAlignment(Pos.CENTER);
    vBox.getChildren().addAll(label1, usernameField, label2, passwordBoxWrapper);

    createAccountButton = new Button("Create Account");
    createAccountButton.setMinWidth(programWindow.getWidth()/3.0);
    createAccountButton.setMinHeight(programWindow.getHeight()/12.0);
    createAccountButton.getStyleClass().add("button");

    var screenBottom = new BorderPane();
    screenBottom.setCenter(createAccountButton);  //there is an error when putting in the password with visbility set to seen

    screen.setTop(screenTop);
    screen.setCenter(vBox);
    screen.setBottom(screenBottom);

    successPopup = new Popup();
    successPopup.setAutoHide(false);
    successPopup.setX(programWindow.getWidth()/2.0);
    successPopup.setY(programWindow.getHeight()/2.0);
    successPopup.getContent().add(new Label("Account Creation Successful"));

    failPopup = new Popup();
    failPopup.setAutoHide(false);
    failPopup.setX(programWindow.getWidth()/2.0);
    failPopup.setY(programWindow.getHeight()/2.0);
    failPopup.getContent().add(new Label("Something Went Wrong"));
  }

  public void initialise() {
    logger.info("Initialising " + this.getClass().getName());
    // Initialise all listeners here
    returnButton.setOnAction(event -> {
      successPopup.hide();
      failPopup.hide();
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

    createAccountButton.setOnAction(event -> {
      String password = passwordField.isVisible() ? passwordField.getText() : passwordVisibleField.getText();

      boolean success = loginController.addNewUser(usernameField.getText(), password);
      usernameField.clear();
      passwordField.clear();
      passwordVisibleField.clear();

      if (success) {
        successPopup.show(programWindow.getStage());

        new Thread(() -> {
          try {
            Thread.sleep(1500);
          } catch (InterruptedException ex) {
            ex.printStackTrace();
          }
          javafx.application.Platform.runLater(() -> successPopup.hide());
        }).start();
      } else {
        failPopup.show(programWindow.getStage());

        new Thread(() -> {
          try {
            Thread.sleep(1500);
          } catch (InterruptedException ex) {
            ex.printStackTrace();
          }
          javafx.application.Platform.runLater(() -> failPopup.hide());
        }).start();
      }
    });
  }
}
