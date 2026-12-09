/**
 * Controls the Group Screen of the Thin Ice application.
 * Displays group information, member progress, and milestones.
 * Handles user actions related to managing group milestones.
 *
 * @authors Lyssa, Becca
 */
package edu.utsa.cs3443.thiniceapplication;

import edu.utsa.cs3443.thiniceapplication.model.Group;
import edu.utsa.cs3443.thiniceapplication.model.GroupManager;
import edu.utsa.cs3443.thiniceapplication.model.Person;
import edu.utsa.cs3443.thiniceapplication.model.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

public class GroupScreenController {

    private GroupManager manager;
    private Group group;

    @FXML
    private Label groupNameLabel;

    @FXML
    private Button logOutButton;

    @FXML
    private VBox memberVBox;

    @FXML
    private Button personalOverviewButton;

    @FXML
    private ScrollPane memberPane;

    @FXML
    private Label groupIDLabel;

    @FXML
    private Label completionLabel;

    @FXML
    private Label errorLabel;

    @FXML
    private ProgressBar groupProgressBar;

    /*@FXML
    private ListView<String> membersList; */

    @FXML
    private ListView<String> milestonesList;

    @FXML
    private TextField milestoneNameField;

    @FXML
    private TextField descriptionField;

    @FXML
    private DatePicker dueDatePicker;

    /**
     * Initializes the Group Screen by getting the current manager
     * and selected group, then displaying the group information.
     */
    @FXML
    public void initialize(){
        //get the manager and current group
        manager = LoginController.getManager();

        if(manager == null){
            return;
        }

        group = manager.getCurrentGroup();

        if(group == null){
            groupNameLabel.setText("No group selected");
            return;
        }

        refreshScreen();
    }

    /**
     * Creates a display for a group member, including their name
     * and current completion percentage.
     *
     * @param name the member's name
     * @param percentage the member's completion percentage
     * @return a VBox containing the member's information
     */
    private VBox createGroupMemberDisplay(String name, double percentage){
        VBox grid = new VBox();
        grid.setSpacing(7);
        grid.setPadding(new Insets(5));

        String per = String.format("%.2f" , percentage*100) + "% Complete";

        //add the progress bars
        //the rest of the children
        ProgressBar bar = new ProgressBar(percentage);
        bar.setPrefWidth(200);
        bar.setStyle("-fx-accent: #d2b4db");
        Label label = new Label(per);
        Label nameLabel = new Label(name);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        grid.getChildren().add(nameLabel);
        grid.getChildren().add(bar);
        grid.getChildren().add(label);


        return grid;
    }

    /**
     * Refreshes the screen with the current group information,
     * member completion percentages, and milestone statuses.
     */
    private void refreshScreen(){
        //display the group information
        groupNameLabel.setText(group.getName());
        groupIDLabel.setText("Group ID: " + group.getGroupID());

        double completion = group.calculateCompletion();
        groupProgressBar.setProgress(completion);
        completionLabel.setText(String.format("%.2f%% Complete", completion * 100));

        //display the group members and their percentages
        VBox hold = new VBox();
        for(Person member : group.getMembers()){
            if(member != null){
                hold.getChildren().add(createGroupMemberDisplay(member.getName(), member.calculateCompletion(group.getGroupID())));
                hold.getChildren().add(new Separator());
            }
        }
        memberPane.setContent(hold);

        //display the milestones and their status
        milestonesList.getItems().clear();
        group.getMilestones().sort(Comparator.comparing(Task::getDueDate));
        for(Task milestone : group.getMilestones()){
            String status = milestone.isComplete() ? "Completed" : "Incomplete";
            milestonesList.getItems().add(milestone.getName() + " | Due: " + milestone.getDueDate() + " | " + status);
        }
    }

    /**
     * Handles adding a new milestone when the add button is pressed.
     * Checks the entered information and asks GroupManager to save it.
     *
     * @param event the button press event
     */
    @FXML
    private void addMilestonePressed(ActionEvent event){
        if(group == null){
            return;
        }

        String name = milestoneNameField.getText().trim();
        String description = descriptionField.getText().trim();
        LocalDate dueDate = dueDatePicker.getValue();

        //check that the required fields are filled
        if(name.isEmpty() || dueDate == null){
            errorLabel.setText("Enter a milestone name and due date.");
            return;
        }

        //commas interfere with the csv file
        if(name.contains(",") || description.contains(",")){
            errorLabel.setText("Please do not use commas.");
            return;
        }

        Task milestone = new Task(name, description, dueDate, false, group.getGroupID());

        //save the milestone and clear the fields
        if(manager.addMilestone(group, milestone)){
            milestoneNameField.clear();
            descriptionField.clear();
            dueDatePicker.setValue(null);
            errorLabel.setText("Milestone added and saved!");
        }
        else{
            group.removeMilestone(milestone);
            errorLabel.setText("Unable to save milestone.");
        }

        refreshScreen();
    }

    /**
     * Handles marking the selected milestone as completed.
     * Displays a message depending on whether the changes were saved.
     *
     * @param event the button press event
     */
    @FXML
    private void completeMilestonePressed(ActionEvent event){
        if(group == null){
            return;
        }

        int index = milestonesList.getSelectionModel().getSelectedIndex();

        if(index < 0){
            errorLabel.setText("Select a milestone first.");
            return;
        }

        Task milestone = group.getMilestones().get(index);
        boolean previousStatus = milestone.isComplete();


        if(manager.completeMilestone(group, milestone)){
            errorLabel.setText("Milestone completed and saved!");
        }
        else{
            //restore the previous status if saving fails
            if(!previousStatus){
                milestone.markIncomplete();
            }
            errorLabel.setText("Unable to save changes.");
        }

        refreshScreen();
    }

    /**
     * Handles changing the selected milestone back to incomplete.
     *
     * @param event the button press event
     */
    @FXML
    private void incompleteMilestonePressed(ActionEvent event){
        if(group == null){
            return;
        }

        int index = milestonesList.getSelectionModel().getSelectedIndex();

        if(index < 0){
            errorLabel.setText("Select a milestone first.");
            return;
        }

        Task milestone = group.getMilestones().get(index);
        boolean previousStatus = milestone.isComplete();


        if(manager.incompleteMilestone(group, milestone)){
            errorLabel.setText("Milestone marked incomplete.");
        }
        else{
            if(previousStatus){
                milestone.markComplete();
            }
            errorLabel.setText("Unable to save changes.");
        }

        refreshScreen();
    }

    /**
     * Handles removing the selected milestone from the group.
     * Restores the milestone if saving the removal fails.
     *
     * @param event the button press event
     */
    @FXML
    private void removeMilestonePressed(ActionEvent event){
        if(group == null){
            return;
        }

        int index = milestonesList.getSelectionModel().getSelectedIndex();

        if(index < 0){
            errorLabel.setText("Select a milestone first.");
            return;
        }

        Task milestone = group.getMilestones().get(index);

        if(manager.removeMilestone(group, milestone)){
            errorLabel.setText("Milestone removed and saved!");
        }
        else{
            //add the milestone back if saving fails
            group.getMilestones().add(index, milestone);
            errorLabel.setText("Unable to save changes.");
        }

        refreshScreen();
    }

    /**
     * Returns the user to the Main Screen.
     *
     * @param event the button press event
     */
    @FXML
    private void backButtonPressed(ActionEvent event){
        //return to the main screen
        try{
            FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("main-screen.fxml"));
            Scene scene = new Scene(loader.load());

            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            stage.setTitle("Main Screen");
            stage.setScene(scene);
            stage.show();
        }
        catch(IOException e){
            errorLabel.setText("Unable to return to main screen.");
            e.printStackTrace();
        }
    }

    /**
     * Opens the Personal Overview screen.
     *
     * @param event the button press event
     */
    @FXML
    public void personalOverviewPressed(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("personal-overview.fxml"));
            Scene scene = new Scene(loader.load());

            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            stage.setTitle("Personal Overview");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            errorLabel.setText("Unable to open personal overview.");
            e.printStackTrace();
        }
    }

    /**
     * Logs the current user out and opens the login screen.
     *
     * @param event the button press event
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


}
