
package edu.utsa.cs3443.thiniceapplication;

import edu.utsa.cs3443.thiniceapplication.model.Group;
import edu.utsa.cs3443.thiniceapplication.model.GroupManager;
import edu.utsa.cs3443.thiniceapplication.model.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Array;
import java.util.ArrayList;

public class MainScreenController {

    private static GroupManager manager;

    @FXML
    private Button createButton;

    @FXML
    private Button goButton;

    @FXML
    private TextField groupIDTextField;

    @FXML
    private TextField groupNameTextField;

    @FXML
    private Button joinButton;

    @FXML
    private Label userLabel;

    @FXML
    private Button logOutButton;

    @FXML
    private Label errorLabel;

    @FXML
    private Button personalOverviewButton;

    @FXML
    private Accordion groups;

    @FXML
    private TilePane groupsDisplay;

    @FXML
    private ToggleGroup toggleGroup;

    public static GroupManager getManager() {
        return manager;
    }

    @FXML
    public void initialize() {

        manager = LoginController.getManager();
        manager.findAllUserGroups();

        userLabel.setText(
                manager.getCurrentUser().getName()
        );

        toggleGroup = new ToggleGroup();

        for (Group group : manager.getGroups()) {
            groupsDisplay.getChildren().add(
                    0,
                    createUniformLayout(
                            group.getName(),
                            group.calculateCompletion()
                    )
            );
        }
    }

    private VBox createUniformLayout(
            String name, double percentage) {

        VBox grid = new VBox();
        grid.setSpacing(10);
        grid.setPadding(new Insets(20));

        String per = String.format(
                "%.2f", percentage * 100
        ) + "% Complete";

        RadioButton button = new RadioButton(name);

        grid.getChildren().add(button);
        button.setToggleGroup(toggleGroup);

        ProgressBar bar = new ProgressBar(percentage);
        Label label = new Label(per);

        grid.getChildren().add(bar);
        grid.getChildren().add(label);

        return grid;
    }

    @FXML
    void createButtonPressed(ActionEvent event) {

        String groupName =
                groupNameTextField.getText().trim();

        if (manager.doesGroupExistFromName(groupName)) {
            errorLabel.setText(
                    "This group already exists!"
            );
        }

        else if (groupName.isEmpty()) {
            errorLabel.setText(
                    "You need a group name!"
            );
        }

        else {

            Group group =
                    manager.makeNewGroup(groupName);

            manager.addGroup(group);
            group.addMember(manager.getCurrentUser());
            group.setGroupLeader(manager.getCurrentUser());

            try {

                File groupFile = new File(
                        "./data/groups",
                        group.getGroupID() + ".csv"
                );

                if (groupFile.createNewFile()) {

                    System.out.println(
                            "Successful group creation."
                    );

                    groupNameTextField.setText("");

                    groupsDisplay.getChildren().add(
                            0,
                            createUniformLayout(groupName, 0)
                    );

                    FileWriter fw =
                            new FileWriter(groupFile);

                    fw.write(
                            manager.convertGroupToLines(group)
                    );

                    fw.close();

                } else {

                    System.out.println(
                            "Something went wrong when trying to create the new group file."
                    );
                }

            } catch (IOException e) {

                System.out.println(
                        "Failed to make new group: "
                                + e.getMessage()
                );
            }

            // TODO: Go to the new group's screen.
        }
    }

    @FXML
    void joinButtonPressed(ActionEvent event) {

        String gID =
                groupIDTextField.getText().trim();

        if (gID.isEmpty()) {
            errorLabel.setText(
                    "You need a group ID!"
            );
        }

        else if (gID.charAt(0) != 'g') {
            errorLabel.setText(
                    "Group IDs must start with g!"
            );
        }

        else if (!manager.doesGroupExist(gID)) {
            errorLabel.setText(
                    "Group doesn't exist!"
            );
        }

        else {

            Group group = manager.loadGroupFromFile(
                    new File("./data/groups/" + gID + ".csv")
            );

            if (group == null) {
                errorLabel.setText("Unable to load group.");
                return;
            }

            manager.addMemberToGroup(
                    group,
                    manager.getCurrentUser()
            );

            boolean alreadyListed = false;

            for (Group existingGroup : manager.getGroups()) {
                if (existingGroup.getGroupID().equals(gID)) {
                    alreadyListed = true;
                    break;
                }
            }

            if (!alreadyListed) {

                manager.addGroup(group);

                groupsDisplay.getChildren().add(
                        0,
                        createUniformLayout(
                                group.getName(),
                                group.calculateCompletion()
                        )
                );
            }

            // TODO: Go to the joined group's screen.
        }
    }

    @FXML
    void goButtonPressed(ActionEvent event) {

        RadioButton toggled =
                (RadioButton) toggleGroup.getSelectedToggle();

        if (toggled == null) {
            errorLabel.setText("Please select a group!");
            return;
        }

        for (Group group : manager.getGroups()) {

            if (group.getName().equals(
                    toggled.getText().trim())) {

                manager.setCurrentGroup(group);

                try {

                    FXMLLoader loader = new FXMLLoader(
                            ThinIceApplication.class.getResource(
                                    "group-screen.fxml"
                            )
                    );

                    Scene scene =
                            new Scene(loader.load(), 800, 550);

                    Node node = (Node) event.getSource();

                    Stage stage =
                            (Stage) node.getScene().getWindow();

                    stage.setTitle("Group Overview");
                    stage.setScene(scene);
                    stage.show();

                } catch (IOException e) {

                    errorLabel.setText(
                            "Unable to open group screen."
                    );

                    e.printStackTrace();
                }

                return;
            }
        }

        errorLabel.setText("Group not found!");
    }

    @FXML
    void logOutPressed(ActionEvent event) {

        LoginController.setCurrentUser(null);
        manager.clearSessionData();

        Node node = (Node) event.getSource();

        Stage stage =
                (Stage) node.getScene().getWindow();

        FXMLLoader fxmlLoader = new FXMLLoader(
                ThinIceApplication.class.getResource(
                        "login-screen.fxml"
                )
        );

        Scene scene;

        try {

            scene = new Scene(
                    fxmlLoader.load(), 372, 400.0
            );

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        stage.setTitle("Log In");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    void personalOverviewPressed(ActionEvent event) {

        // Open the personal overview.

    }
}
