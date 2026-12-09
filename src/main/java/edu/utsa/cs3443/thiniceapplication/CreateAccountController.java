/**
 * Handles the create-account screen for Thin Ice.
 * Checks sign-up inputs, sends new account info to GroupManager,
 * and switches screens.
 *
 * @authors Ethan, Becca
 */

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

    /**
     * Sets up the shared GroupManager when the create-account screen opens.
     */
    @FXML
    public void initialize() {
        groupManager = LoginController.getManager();
        if (groupManager == null) {
            groupManager = new GroupManager();
            LoginController.setManager(groupManager);
        }
    }

    /**
     * Checks the sign-up fields, creates the account through GroupManager,
     * and opens the main screen if it works.
     *
     * @param event action event from pressing the create account button
     */
    @FXML
    public void createAccountButtonPressed(ActionEvent event) {
        String name = nameTextField.getText().trim();
        String username = usernameTextField.getText().trim();
        String password = passwordTextField.getText().trim();

        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("ERROR: One or more fields are empty.");
            return;
        } else if (username.contains(" ")) {
            errorLabel.setText("ERROR: Username cannot contain spaces.");
            return;
        } else if (password.length() < 6) {
            errorLabel.setText("ERROR: Insufficient password length. Should be 6 or more characters.");
            return;
        } else if (name.contains(",") || username.contains(",") || password.contains(",")) {
            errorLabel.setText("ERROR: Fields cannot contain a comma.");
            return;
        }

        if (groupManager == null) {
            groupManager = new GroupManager();
            LoginController.setManager(groupManager);
        }

        try {
            groupManager.registerNewUser(username, password, name);
            LoginController.setCurrentUser(groupManager.getCurrentUser());
            switchScene(event, "main-screen.fxml", "Main View", 800, 500);
        } catch (Exception e) {
            errorLabel.setText("ERROR: " + e.getMessage());
        }
    }

    /**
     * Goes back to the login screen without making an account.
     *
     * @param event action event from pressing the back button
     */
    @FXML
    public void backButtonPressed(ActionEvent event) {
        switchScene(event, "login-screen.fxml", "Log In", 376, 281);
    }

    /**
     * Loads a new FXML screen into the current window.
     *
     * @param event    action event from the button pressed
     * @param fxmlFile name of the FXML file to load
     * @param title    title for the window
     * @param width    width of the new scene
     * @param height   height of the new scene
     */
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

    /**
     * Returns the shared GroupManager.
     *
     * @return the shared GroupManager
     */
    public static GroupManager getGroupManager() {
        return groupManager;
    }

    /**
     * Updates the shared GroupManager.
     *
     * @param manager the GroupManager to use
     */
    public static void setGroupManager(GroupManager manager) {
        groupManager = manager;
    }
}