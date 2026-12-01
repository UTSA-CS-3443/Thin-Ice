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

    @FXML
    private static Person currentUser;

    private static GroupManager manager;

    public void loginButtonPressed(ActionEvent event) {

        String username = userField.getText().trim();
        String password = passwordField.getText().trim();

        //warning label if any are empty
        if(username.isEmpty() || username == null || password.isEmpty() || password == null){
            errorLabel.setText("ERROR: One or more fields are empty.");
        }

        //otherwise, make the user
        else {

            //create a user
            currentUser = Person.logIn(username, password);
            manager = new GroupManager();
            manager.setCurrentUser(LoginController.getCurrentUser());

            //make sure it is valid
            if (currentUser == null) {
                errorLabel.setText("ERROR: Username or password is incorrect.");
            }
            else {
                //send the user to main-screen.fxml
                Node node = (Node) event.getSource();
                Stage stage = (Stage) node.getScene().getWindow();

                FXMLLoader fxmlLoader = new FXMLLoader(ThinIceApplication.class.getResource("main-screen.fxml"));
                Scene scene = null;
                try {
                    scene = new Scene(fxmlLoader.load(), 800, 500);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

                stage.setTitle("Main View");
                stage.setScene(scene);
                stage.show();
            }
        }

    }
    // Switch to create account screen
    @FXML
    public void createAccountButtonPressed(ActionEvent event) {
        try {
            // Get current window
            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            // Load and show new screen
            FXMLLoader fxmlLoader = new FXMLLoader(ThinIceApplication.class.getResource("create-account.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 376, 320);
            stage.setTitle("Create Account");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void setCurrentUser(Person user){
        currentUser = user;
    }
    public static Person getCurrentUser(){
        return currentUser;
    }

    public static GroupManager getManager() {
        return manager;
    }

    public static void setManager(GroupManager manager) {
        LoginController.manager = manager;
    }
}
