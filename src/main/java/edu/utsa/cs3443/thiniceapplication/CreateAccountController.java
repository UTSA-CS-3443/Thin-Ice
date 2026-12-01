package edu.utsa.cs3443.thiniceapplication;

import edu.utsa.cs3443.thiniceapplication.model.GroupManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class CreateAccountController {

    // Shared GroupManager across screens
    private static GroupManager groupManager;

    @FXML
    private TextField nameTextField;

    @FXML
    private TextField usernameTextField;

    @FXML
    private PasswordField passwordTextField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button createButton;

    @FXML
    private Button backButton;

    // Grab existing manager when screen opens
    @FXML
    public void initialize() {
        groupManager = LoginController.getManager();
        if (groupManager == null) {
            groupManager = new GroupManager();
            LoginController.setManager(groupManager);
        }
    }

    // Register user and go back to login
    @FXML
    public void createAccountButtonPressed(ActionEvent event) {
        String name = nameTextField.getText().trim();
        String username = usernameTextField.getText().trim();
        String password = passwordTextField.getText().trim();

        // Stop if any box is blank, contains commas, or has a bad length
        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("ERROR: One or more fields are empty.");
            return;
        }
        else if(password.length() < 6){
            errorLabel.setText("ERROR: Insufficient password length. Should be 6 or more characters.");
            return;
        }
        else if(name.contains(",") || username.contains(",") || password.contains(",")){
            errorLabel.setText("ERROR: Fields cannot contain a comma.");
            return;
        }

        if (groupManager == null) {
            groupManager = new GroupManager();
            LoginController.setManager(groupManager);
        }

        try {
            // Create account file and set name if entered
            groupManager.registerNewUser(username, password, name);
            if (groupManager.getCurrentUser() != null) {
                groupManager.getCurrentUser().setName(name);
            }


            LoginController.setCurrentUser(groupManager.getCurrentUser());
            switchScene(event, "main-screen.fxml", "Log In", 800, 500);
        } catch (Exception e) {
            errorLabel.setText("ERROR: " + e.getMessage());
        }
    }

    // Return to login screen without creating account
    @FXML
    public void backButtonPressed(ActionEvent event) {
        switchScene(event, "login-screen.fxml", "Log In", 376, 281);
    }

    // Switch active JavaFX scene
    private void switchScene(ActionEvent event, String fxmlFile, String title, double width, double height) {
        try {
            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            FXMLLoader fxmlLoader = new FXMLLoader(ThinIceApplication.class.getResource(fxmlFile));
            Scene scene = new Scene(fxmlLoader.load(), width, height);

            stage.setTitle(title);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static GroupManager getGroupManager() {
        return groupManager;
    }

    public static void setGroupManager(GroupManager manager) {
        groupManager = manager;
    }
}