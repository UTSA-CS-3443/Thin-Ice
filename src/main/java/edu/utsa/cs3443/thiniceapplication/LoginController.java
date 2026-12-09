/**
 * Handles the login screen for Thin Ice.
 * Checks login info, keeps track of who is logged in, and opens the
 * main screen or create-account screen.
 *
 * @authors Ethan, Becca
 */

package edu.utsa.cs3443.thiniceapplication;

import edu.utsa.cs3443.thiniceapplication.model.GroupManager;
import edu.utsa.cs3443.thiniceapplication.model.Person;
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

public class LoginController {

    @FXML
    private Button loginButton;

    @FXML
    private Button createAccountButton;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField userField;

    @FXML
    private Label errorLabel;

    private static Person currentUser;

    private static GroupManager manager;

    /**
     * Checks the login inputs, logs the user in, and opens the main screen
     * if the username and password match.
     *
     * @param event action event from pressing the login button
     */
    @FXML
    public void loginButtonPressed(ActionEvent event) {
        String username = userField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("ERROR: One or more fields are empty.");
            return;
        }

        currentUser = Person.logIn(username, password);
        if (currentUser == null) {
            errorLabel.setText("ERROR: Username or password is incorrect.");
            return;
        }

        if (manager == null) {
            manager = new GroupManager();
        }
        manager.setCurrentUser(currentUser);

        try {
            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            FXMLLoader fxmlLoader = new FXMLLoader(ThinIceApplication.class.getResource("main-screen.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 800, 500);

            stage.setTitle("Main View");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Opens the create-account screen.
     *
     * @param event action event from pressing the create account button
     */
    @FXML
    public void createAccountButtonPressed(ActionEvent event) {
        try {
            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            FXMLLoader fxmlLoader = new FXMLLoader(ThinIceApplication.class.getResource("create-account.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 376, 320);
            stage.setTitle("Create Account");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets who is currently logged in.
     *
     * @param user the logged-in user
     */
    public static void setCurrentUser(Person user) {
        currentUser = user;
    }

    /**
     * Returns who is currently logged in.
     *
     * @return the current user, or null if nobody is logged in
     */
    public static Person getCurrentUser() {
        return currentUser;
    }

    /**
     * Returns the shared GroupManager.
     *
     * @return the shared GroupManager
     */
    public static GroupManager getManager() {
        return manager;
    }

    /**
     * Updates the shared GroupManager.
     *
     * @param manager the GroupManager to use
     */
    public static void setManager(GroupManager manager) {
        LoginController.manager = manager;
    }
}