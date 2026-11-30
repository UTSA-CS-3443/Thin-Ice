
package edu.utsa.cs3443.thiniceapplication;

import edu.utsa.cs3443.thiniceapplication.model.Group;
import edu.utsa.cs3443.thiniceapplication.model.GroupManager;
import edu.utsa.cs3443.thiniceapplication.model.Person;
import edu.utsa.cs3443.thiniceapplication.model.Task;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class GroupScreenController {

    private GroupManager manager;
    private Group group;

    @FXML
    private Label groupNameLabel;

    @FXML
    private Label groupIDLabel;

    @FXML
    private Label completionLabel;

    @FXML
    private Label errorLabel;

    @FXML
    private ProgressBar groupProgressBar;

    @FXML
    private ListView<String> membersList;

    @FXML
    private ListView<String> milestonesList;

    @FXML
    private TextField milestoneNameField;

    @FXML
    private TextField descriptionField;

    @FXML
    private DatePicker dueDatePicker;

    @FXML
    public void initialize() {

        manager = MainScreenController.getManager();

        if (manager == null) {
            return;
        }

        group = manager.getCurrentGroup();

        if (group == null) {
            groupNameLabel.setText("No group selected");
            return;
        }

        refreshScreen();
    }

    private void refreshScreen() {

        groupNameLabel.setText(group.getName());

        groupIDLabel.setText(
                "Group ID: " + group.getGroupID()
        );

        double completion = group.calculateCompletion();

        groupProgressBar.setProgress(completion);

        completionLabel.setText(
                String.format("%.2f%% Complete",
                        completion * 100)
        );

        membersList.getItems().clear();

        for (Person member : group.getMembers()) {

            if (member != null) {
                membersList.getItems().add(member.getName());
            }
        }

        milestonesList.getItems().clear();

        for (Task milestone : group.getMilestones()) {

            String status = milestone.isComplete()
                    ? "Completed"
                    : "Incomplete";

            milestonesList.getItems().add(
                    milestone.getName()
                            + " | Due: "
                            + milestone.getDueDate()
                            + " | "
                            + status
            );
        }
    }

    @FXML
    private void addMilestonePressed(ActionEvent event) {

        if (group == null) {
            return;
        }

        String name = milestoneNameField.getText().trim();
        String description = descriptionField.getText().trim();
        LocalDate dueDate = dueDatePicker.getValue();

        if (name.isEmpty() || dueDate == null) {

            errorLabel.setText(
                    "Enter a milestone name and due date."
            );

            return;
        }

        if (name.contains(",") || description.contains(",")) {

            errorLabel.setText("Please do not use commas.");

            return;
        }

        Task milestone = new Task(
                name,
                description,
                dueDate,
                false,
                group.getGroupID()
        );

        group.addMilestone(milestone);

        if (manager.saveDataToFile(group)) {

            milestoneNameField.clear();
            descriptionField.clear();
            dueDatePicker.setValue(null);

            errorLabel.setText("Milestone added and saved!");

        } else {

            group.removeMilestone(milestone);

            errorLabel.setText("Unable to save milestone.");
        }

        refreshScreen();
    }

    @FXML
    private void completeMilestonePressed(ActionEvent event) {

        if (group == null) {
            return;
        }

        int index = milestonesList
                .getSelectionModel()
                .getSelectedIndex();

        if (index < 0) {

            errorLabel.setText("Select a milestone first.");

            return;
        }

        Task milestone = group.getMilestones().get(index);

        boolean previousStatus = milestone.isComplete();

        group.completeMilestone(milestone);

        if (manager.saveDataToFile(group)) {

            errorLabel.setText("Milestone completed and saved!");

        } else {

            if (!previousStatus) {
                milestone.markIncomplete();
            }

            errorLabel.setText("Unable to save changes.");
        }

        refreshScreen();
    }

    @FXML
    private void incompleteMilestonePressed(ActionEvent event) {

        if (group == null) {
            return;
        }

        int index = milestonesList
                .getSelectionModel()
                .getSelectedIndex();

        if (index < 0) {

            errorLabel.setText("Select a milestone first.");

            return;
        }

        Task milestone = group.getMilestones().get(index);

        boolean previousStatus = milestone.isComplete();

        milestone.markIncomplete();

        if (manager.saveDataToFile(group)) {

            errorLabel.setText("Milestone marked incomplete.");

        } else {

            if (previousStatus) {
                milestone.markComplete();
            }

            errorLabel.setText("Unable to save changes.");
        }

        refreshScreen();
    }

    @FXML
    private void removeMilestonePressed(ActionEvent event) {

        if (group == null) {
            return;
        }

        int index = milestonesList
                .getSelectionModel()
                .getSelectedIndex();

        if (index < 0) {

            errorLabel.setText("Select a milestone first.");

            return;
        }

        Task milestone = group.getMilestones().get(index);

        group.removeMilestone(milestone);

        if (manager.saveDataToFile(group)) {

            errorLabel.setText("Milestone removed and saved!");

        } else {

            group.getMilestones().add(index, milestone);

            errorLabel.setText("Unable to save changes.");
        }

        refreshScreen();
    }

    @FXML
    private void backButtonPressed(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    ThinIceApplication.class.getResource(
                            "main-screen.fxml"
                    )
            );

            Scene scene = new Scene(loader.load());

            Node node = (Node) event.getSource();

            Stage stage = (Stage) node.getScene().getWindow();

            stage.setTitle("Main Screen");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {

            errorLabel.setText(
                    "Unable to return to main screen."
            );

            e.printStackTrace();
        }
    }
}
