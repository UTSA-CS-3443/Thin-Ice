/**
 ** Controller for the main screen of the Thin Ice application, managing group
 *  creation, joining, leaving, navigation, and session logout.
 *
 * @authors Becca, Arlyssia, Milena
 */

package edu.utsa.cs3443.thiniceapplication;

import edu.utsa.cs3443.thiniceapplication.model.Group;
import edu.utsa.cs3443.thiniceapplication.model.GroupManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class MainScreenController {

    //attributes
    //this is going to be the attribute referenced through the other screens
    private static GroupManager manager;

    @FXML
    private Label mainErrorLabel;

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
    private Button leaveGroupButton;

    @FXML
    private Button personalOverviewButton;

    @FXML
    private TilePane groupsDisplay;

    //toggle group to have only one option selected at a time
    @FXML
    private ToggleGroup toggleGroup;

    /**
     * Initializes the controller after FXML loading by retrieving the active
     * group manager, loading the current user's groups, setting the user label,
     * and populating group cards in the display pane.
     */
    @FXML
    public void initialize(){
        //obtain the manager and find all the appropriate user groups
        manager = LoginController.getManager();
        manager.findAllUserGroups();
        manager.setCurrentGroup(null);
        userLabel.setText(manager.getCurrentUser().getName());

        toggleGroup = new ToggleGroup();

        //create each vbox per group and put it at the front of the display
        for(Group group : manager.getGroups()){
            groupsDisplay.getChildren().add(0, createUniformLayout(group.getName(), group.calculateCompletion()));
        }

    }

    //create the vbox cards

    /**
     * Create a card for each group the current user is a part of,
     * including a radio button so the user can navigate to the group
     *
     * @param name, the name of the group
     * @param percentage, the calculated percentage completion
     * @return VBox, the group's card
     */
    private VBox createUniformLayout(String name, double percentage){
        VBox grid = new VBox();
        grid.setStyle("-fx-background-color: white; -fx-border-color: grey; -fx-border-width: 0.5; -fx-background-radius: 15; -fx-border-radius: 15");

        grid.setSpacing(10);
        grid.setMaxWidth(200);
        grid.setPadding(new Insets(20));

        String per = String.format("%.2f" , percentage*100) + "% Complete";

        //radiobuttons to check which is selected and go to it
        RadioButton button = new RadioButton(name);
        button.setStyle("-fx-font-weight: bold;-fx-text-fill: #3f204a");
        grid.getChildren().add(button);
        button.setToggleGroup(toggleGroup);


        //the rest of the children (progress bars, etc)
        ProgressBar bar = new ProgressBar(percentage);
        bar.setPrefWidth(150);
        Label label = new Label(per);
        bar.setStyle("-fx-accent: #d2b4db");
        Label nextMilestone = null;
        for(Group group : manager.getGroups()) {
            if (group.getName().equals(name) && group.getNextMilestone() != null) {
                String mile = "Up next: " + group.getNextMilestone().getName();
                nextMilestone = new Label (mile);
                break;
            }
        }

        grid.getChildren().add(bar);
        grid.getChildren().add(label);
        label.setStyle("-fx-font-weight: bold");

        //update the next milestone label to display properly
        if(nextMilestone == null){
            nextMilestone = new Label("No new milestones.");
        }

        nextMilestone.setStyle("-fx-font-size: 10px");
        grid.getChildren().add(nextMilestone);

        return grid;
    }

    /**
     * Handles creating a new group from the group name text field, creating and saving its
     * CSV file, adding its card to the display, and navigating to the group
     * overview screen when validation succeeds.
     *
     * @param event, the action event triggered by pressing the create button
     */
    @FXML
    public void createButtonPressed(ActionEvent event) {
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
                if(manager.createNewGroupInFiles(group)){
                    System.out.println("Successful group creation.");
                    groupNameTextField.setText(""); //clear the group field
                    //add it to the front of the display, it starts at zero
                    groupsDisplay.getChildren().add(0, createUniformLayout(groupName, 0));

                }
                else{
                    System.out.println("Something went wrong when trying to create the new group file.");
                }

            }
            catch (IOException e){
                System.out.println("Failed to make new group: " + e.getMessage());
            }

            manager.setCurrentGroup(group);

            try{
                FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("group-screen.fxml"));
                Scene scene = new Scene(loader.load(), 800, 500);
                Node node = (Node) event.getSource();
                Stage stage = (Stage) node.getScene().getWindow();
                stage.setTitle("Group Overview");
                stage.setScene(scene);
                stage.show();
            }
            catch(IOException e){
                mainErrorLabel.setText("Unable to open group screen.");
                System.out.println(e.getMessage());
            }
        }
    }

    /**
     * Handles joining an existing group using the entered group ID, adding the
     * current user as a member, updating the display, and opening the group
     * overview screen when validation succeeds.
     *
     * @param event, the action event triggered by pressing the join button
     */
    @FXML
    public void joinButtonPressed(ActionEvent event) {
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

            //then we send the user to that group
            manager.setCurrentGroup(group);

            try{
                FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("group-screen.fxml"));
                Scene scene = new Scene(loader.load(), 800, 500);
                Node node = (Node) event.getSource();
                Stage stage = (Stage) node.getScene().getWindow();
                stage.setTitle("Group Overview");
                stage.setScene(scene);
                stage.show();
            }
            catch(IOException e){
                mainErrorLabel.setText("Unable to open group screen.");
                System.out.println(e.getMessage());
            }
        }

    }

    /**
     * Removes the current user from the group associated with the selected
     * radio button, removes its card from the display, and refreshes the
     * user's group list.
     *
     * @param event, the action event triggered by pressing the leave group button
     */
    @FXML
    public void leaveButtonPressed(ActionEvent event) {
        RadioButton toggled = (RadioButton) toggleGroup.getSelectedToggle();

        if(toggled == null){
            mainErrorLabel.setText("Please select a group!");
            return;
        }

        String groupNameToLeave = toggled.getText().trim();

        //leave the group and save the data
        Group groupToLeave = null;
        for(Group group : manager.getGroups()) {
            if (group.getName().equals(groupNameToLeave)) {
                groupToLeave = group;
            }
        }
        if(groupToLeave != null){
            manager.removeMemberFromGroup(groupToLeave, manager.getCurrentUser());
        }

        //remove it visually from the screen
        Node cardToRemove = null;
        for (Node node : groupsDisplay.getChildren()) { //check all the nodes
            if (node instanceof VBox) { //if we get a VBox, we are on the right track
                VBox card = (VBox) node;
                if (!card.getChildren().isEmpty() && card.getChildren().get(0) instanceof RadioButton) { //if the first item in the VBox is a button, we are closer
                    RadioButton rb = (RadioButton) card.getChildren().get(0);
                    if (rb.getText().equals(groupNameToLeave)) { //if the button is the group we want to leave, save that card
                        cardToRemove = card;
                        break;
                    }
                }
            }
        }

        if (cardToRemove != null) {
            groupsDisplay.getChildren().remove(cardToRemove); //get rid of the saved card
        }

        toggleGroup.selectToggle(null); //no more selection
        manager.findAllUserGroups();

        mainErrorLabel.setText("Successful removal.");
    }

    /**
     * Opens the group overview screen for the group selected in the toggle
     * group, or displays a prompt if no group is selected.
     *
     * @param event, the action event triggered by pressing the go button
     */
    @FXML
    public void goButtonPressed(ActionEvent event) {
        RadioButton toggled = (RadioButton) toggleGroup.getSelectedToggle();

        if(toggled == null){
            mainErrorLabel.setText("Please select a group!");
            return;
        }

        for(Group group : manager.getGroups()){
            if(group.getName().equals(toggled.getText().trim())){
                manager.setCurrentGroup(group);

                try{
                    FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("group-screen.fxml"));
                    Scene scene = new Scene(loader.load(), 800, 500);
                    Node node = (Node) event.getSource();
                    Stage stage = (Stage) node.getScene().getWindow();
                    stage.setTitle("Group Overview");
                    stage.setScene(scene);
                    stage.show();
                }
                catch(IOException e){
                    mainErrorLabel.setText("Unable to open group screen.");
                    System.out.println(e.getMessage());
                }
                return;
            }
        }
    }
    /**
     * Clears the current user and session data, then returns the stage to the
     * login screen.
     *
     * @param event, the action event triggered by pressing the log out button
     */
    @FXML
    public void logOutPressed(ActionEvent event) {
        //clear all session data
        LoginController.setCurrentUser(null);
        manager.clearSessionData();

        //send the user to main-screen.fxml
        Node node = (Node) event.getSource();
        Stage stage = (Stage) node.getScene().getWindow();

        FXMLLoader fxmlLoader = new FXMLLoader(ThinIceApplication.class.getResource("login-screen.fxml"));
        Scene scene = null;
        try {
            scene = new Scene(fxmlLoader.load(), 376, 281);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        stage.setTitle("Log In");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Opens the personal overview screen for the current user.
     *
     * @param event, the action event triggered by pressing the personal overview button
     */
    @FXML
    public void personalOverviewPressed(ActionEvent event) {
        try{
            FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("personal-overview.fxml"));
            Scene scene = new Scene(loader.load(), 800, 500);
            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();
            stage.setTitle("Personal Overview");
            stage.setScene(scene);
            stage.show();
        }
        catch(IOException e){
            mainErrorLabel.setText("Unable to open personal screen.");
            System.out.println(e.getMessage());
        }
    }


}