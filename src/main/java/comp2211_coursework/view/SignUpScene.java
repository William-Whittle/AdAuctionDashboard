package comp2211_coursework.view;

import comp2211_coursework.LoginController;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SignUpScene extends BaseScene{

  private static final Logger logger = LogManager.getLogger(SignUpScene.class);

  private final LoginController loginController;

  private TextField usernameField, passwordField;

  private Button createAccountButton, returnButton;

  private Popup successPopup, failPopup;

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

    passwordField = new TextField();
    passwordField.setPromptText("Enter Password");
    passwordField.setMaxWidth(programWindow.getWidth()/1.5);
    passwordField.getStyleClass().add("text-field");

    var vBox = new VBox(40);
    vBox.setAlignment(Pos.CENTER);
    vBox.getChildren().addAll(label1, usernameField, label2, passwordField);

    createAccountButton = new Button("Create Account");
    createAccountButton.setMinWidth(programWindow.getWidth()/3.0);
    createAccountButton.setMinHeight(programWindow.getHeight()/12.0);
    createAccountButton.getStyleClass().add("button");

    var screenBottom = new BorderPane();
    screenBottom.setCenter(createAccountButton);

    screen.setTop(screenTop);
    screen.setCenter(vBox);
    screen.setBottom(screenBottom);

    successPopup = new Popup();
    successPopup.setAutoHide(true);
    successPopup.setX(programWindow.getWidth()/2.0);
    successPopup.setY(programWindow.getHeight()/2.0);
    successPopup.getContent().add(new Label("Account Creation Successful"));

    failPopup = new Popup();
    failPopup.setAutoHide(true);
    failPopup.setX(programWindow.getWidth()/2.0);
    failPopup.setY(programWindow.getHeight()/2.0);
    failPopup.getContent().add(new Label("Something Went Wrong"));

    initialiseButtonListeners();
  }

  public void initialise() {
    logger.info("Initialising " + this.getClass().getName());
    // Initialise all listeners here
    createAccountButton.setOnAction(event -> {
      if (this.loginController.addNewUser(usernameField.getText(),passwordField.getText())) {
        usernameField.clear();
        passwordField.clear();
        successPopup.show(programWindow.getStage());
      } else {
        usernameField.clear();
        passwordField.clear();
        failPopup.show(programWindow.getStage());
      }
    });
  }

  public void initialiseButtonListeners(){
    returnButton.setOnAction(event -> programWindow.startScene(false));
    createAccountButton.setOnAction(new EventHandler<ActionEvent>() {
      @Override
      public void handle(ActionEvent e) {
        loginController.addNewUser(usernameField.getText(), passwordField.getText());
        usernameField.clear();
        passwordField.clear();
      }
    });
    //createAccountButton.setOnAction(event -> loginController.addNewUser(usernameField.getText(), passwordField.getText()));

  }
}
