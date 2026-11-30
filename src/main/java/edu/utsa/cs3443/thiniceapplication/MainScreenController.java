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

    //this is going to be the attribute referenced through the other screens
    private static GroupManager manager;
    public static GroupManager getManager(){
        return manager;
    }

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

    //toggle group to have only one option selected at a time
    @FXML
    private ToggleGroup toggleGroup;

    @FXML
    public void initialize(){
        //obtain the manager and find all the appropriate user groups
        manager = LoginController.getManager();
        manager.findAllUserGroups();
        userLabel.setText(manager.getCurrentUser().getName());

        toggleGroup = new ToggleGroup();



        //create each vbox per group and put it at the front of the display
        for(Group group : manager.getGroups()){
            groupsDisplay.getChildren().add(0, createUniformLayout(group.getName(), group.calculateCompletion()));
        }

    }

    //create the vbox cards
    private VBox createUniformLayout(String name, double percentage){
        VBox grid = new VBox();
        grid.setSpacing(10);
        grid.setPadding(new Insets(20));

        String per = String.format("%.2f" , percentage*100) + "% Complete";

        //add the progress bars and stuff
        //radiobuttons to check which is selected and go to it
        RadioButton button = new RadioButton(name);
        //TODO: Color format it
        grid.getChildren().add(button);
        button.setToggleGroup(toggleGroup);

        //the rest of the children
        ProgressBar bar = new ProgressBar(percentage);
        Label label = new Label(per);
        //TODO: Color format it
        grid.getChildren().add(bar);
        grid.getChildren().add(label);


        return grid;
    }

    @FXML
    void createButtonPressed(ActionEvent event) {
        String groupName = groupNameTextField.getText().trim();
        if(manager.doesGroupExistFromName(groupName)){
            errorLabel.setText("This group already exists!");
        }
        else if(groupName.isEmpty() || groupName == null){
            errorLabel.setText("You need a group name!");
        }
        else if(groupName.contains(",")){
            errorLabel.setText("Cannot contain a comma.");
        }

        else{
            //make the new group
            Group group = manager.makeNewGroup(groupName);
            manager.addGroup(group);
            group.addMember(manager.getCurrentUser());
            //group leader defaults to the creator (Aka current user)
            group.setGroupLeader(manager.getCurrentUser());

            //make the new group file
            try{
                File groupFile = new File("./data/groups",(group.getGroupID() + ".csv"));
                if(groupFile.createNewFile()){
                    System.out.println("Successful group creation.");
                    groupNameTextField.setText(""); //clear the group field

                    //add it to the front of the display, it starts at zero
                    groupsDisplay.getChildren().add(0, createUniformLayout(groupName, 0));

                    FileWriter fw = new FileWriter(groupFile);
                    fw.write(manager.convertGroupToLines(group));
                    fw.close();

                }
                else{
                    System.out.println("Something went wrong when trying to create the new group file.");
                }

            }
            catch (IOException e){
                System.out.println("Failed to make new group: " + e.getMessage());
            }

            //TODO: go to that group's screen
        }
    }


    @FXML
    void joinButtonPressed(ActionEvent event) {
        String gID = groupIDTextField.getText().trim();

        //small error handling
        if( gID == null || gID.isEmpty()){
            errorLabel.setText("You need a group ID!");
        }
        else if(gID.charAt(0) != 'g'){
            errorLabel.setText("Group IDs must start with g!");
        }
        else if(!manager.doesGroupExist(gID)){
            errorLabel.setText("Group doesn't exist!");
        }

        else{
            //search the files for the group
            Group group = manager.loadGroupFromFile(new File("./data/groups/" + gID + ".csv"));
            //add the user to the list of members (updates file in this method)
            manager.addMemberToGroup(group, manager.getCurrentUser());

            //add to the screen
            groupsDisplay.getChildren().add(0, createUniformLayout(group.getName(), group.calculateCompletion()));

            //TODO: go to that group's screen
        }

    }

    @FXML
    void goButtonPressed(ActionEvent event) {
        RadioButton toggled = (RadioButton) toggleGroup.getSelectedToggle();

        if(toggled == null){
            errorLabel.setText("Please select a group!");
            return;
        }

        for(Group group : manager.getGroups()){
            if(group.getName().equals(toggled.getText().trim())){
                manager.setCurrentGroup(group);

                try{
                    FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("group-screen.fxml"));
                    Scene scene = new Scene(loader.load(), 800, 550);
                    Node node = (Node) event.getSource();
                    Stage stage = (Stage) node.getScene().getWindow();
                    stage.setTitle("Group Overview");
                    stage.setScene(scene);
                    stage.show();
                }
                catch(IOException e){
                    errorLabel.setText("Unable to open group screen.");
                }
                return;
            }
        }
    }

    @FXML
    void logOutPressed(ActionEvent event) {
        //clear all session data
        LoginController.setCurrentUser(null);
        manager.clearSessionData();

        //send the user to main-screen.fxml
        Node node = (Node) event.getSource();
        Stage stage = (Stage) node.getScene().getWindow();

        FXMLLoader fxmlLoader = new FXMLLoader(ThinIceApplication.class.getResource("login-screen.fxml"));
        Scene scene = null;
        try {
            scene = new Scene(fxmlLoader.load(), 372, 400.0);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        stage.setTitle("Log In");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    void personalOverviewPressed(ActionEvent event) {
        //open the personal overview
    }

}
