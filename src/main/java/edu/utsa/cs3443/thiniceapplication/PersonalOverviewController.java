package edu.utsa.cs3443.thiniceapplication;

import edu.utsa.cs3443.thiniceapplication.model.Group;
import edu.utsa.cs3443.thiniceapplication.model.GroupManager;
import edu.utsa.cs3443.thiniceapplication.model.Person;
import edu.utsa.cs3443.thiniceapplication.model.Task;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Comparator;

public class PersonalOverviewController {

    private GroupManager groupManager;
    private Person currentUser;

    @FXML
    private ListView<Task> taskCheckList;

    @FXML
    private Label nameLabel;

    @FXML
    private Label usernameLabel;

    @FXML
    private Label percentageLabel;

    @FXML
    private ProgressBar completionPercentage;

    @FXML
    private TextField editUsernameTextField;

    @FXML
    private TextField editNameTextField;

    @FXML
    private Button editUserButton;

    @FXML
    private TextField newTaskTextField;

    @FXML
    private TextField newTaskDescriptionField;

    @FXML
    private DatePicker dueDate;

    @FXML
    private Button addTaskButton;

    @FXML
    private Button backButton;

    @FXML
    private Button logOutButton;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        groupManager = MainScreenController.getManager();
        if (groupManager == null) {
            return;
        }

        currentUser = groupManager.getCurrentUser();
        if (currentUser == null) {
            nameLabel.setText("No User");
            return;
        }

        // Configure CheckBoxListCell so checking/unchecking updates the Task and saves to file
        taskCheckList.setCellFactory(CheckBoxListCell.forListView(task -> {
            BooleanProperty selected = new SimpleBooleanProperty(task.isComplete());
            selected.addListener((obs, wasSelected, isNowSelected) -> {
                if (isNowSelected) {
                    currentUser.completeTask(task);
                } else {
                    task.markIncomplete();
                }
                taskChecked();
            });
            return selected;
        }, new StringConverter<Task>() {
            @Override
            public String toString(Task task) {
                if (task == null) return "";
                String desc = (task.getDescription() != null && !task.getDescription().isEmpty())
                        ? " - " + task.getDescription() : "";
                return task.getName() + desc + " (Due: " + task.getDueDate() + ")";
            }

            @Override
            public Task fromString(String string) {
                return null;
            }
        }));

        refreshDisplay();
    }

    private void refreshDisplay() {
        nameLabel.setText(currentUser.getName());
        usernameLabel.setText("@" + currentUser.getUsername());

        // Sort and display tasks
        currentUser.getTasks().sort(Comparator.comparing(Task::getDueDate));
        taskCheckList.getItems().setAll(currentUser.getTasks());

        updateCompletionProgress();
    }

    private void updateCompletionProgress() {
        double ratio = 0.0;
        Group currentGroup = groupManager.getCurrentGroup();

        // Use group-specific completion if in a group, otherwise overall personal task completion
        if (currentGroup != null) {
            ratio = currentUser.calculateCompletion(currentGroup.getGroupID());
        } else if (!currentUser.getTasks().isEmpty()) {
            long completed = currentUser.getTasks().stream().filter(Task::isComplete).count();
            ratio = (double) completed / currentUser.getTasks().size();
        }

        int wholePercent = (int) Math.round(ratio * 100);
        completionPercentage.setProgress(ratio);
        percentageLabel.setText(wholePercent + "% Complete");
    }

    @FXML
    public void editUserButtonPressed() {
        if (currentUser == null) return;

        String newName = editNameTextField.getText().trim();
        String newUsername = editUsernameTextField.getText().trim();

        if (newName.isEmpty() && newUsername.isEmpty()) {
            statusLabel.setText("Enter a new name or username first.");
            return;
        }

        // Prevent commas that would break CSV parsing
        if (newName.contains(",") || newUsername.contains(",")) {
            statusLabel.setText("Please do not use commas.");
            return;
        }

        currentUser.updateProfile(newName, newUsername);
        groupManager.saveDataToFile(currentUser);

        editNameTextField.clear();
        editUsernameTextField.clear();
        statusLabel.setText("Profile updated!");
        refreshDisplay();
    }

    @FXML
    public void taskChecked() {
        if (currentUser == null) return;
        groupManager.saveDataToFile(currentUser);
        updateCompletionProgress();
        statusLabel.setText("Task status saved!");
    }

    @FXML
    public void addTaskPressed() {
        if (currentUser == null) return;

        String title = newTaskTextField.getText().trim();
        String description = newTaskDescriptionField.getText().trim();
        LocalDate selectedDate = dueDate.getValue();

        if (title.isEmpty() || selectedDate == null) {
            statusLabel.setText("Enter a task name and due date.");
            return;
        }

        if (title.contains(",") || description.contains(",")) {
            statusLabel.setText("Please do not use commas.");
            return;
        }

        String groupID = (groupManager.getCurrentGroup() != null)
                ? groupManager.getCurrentGroup().getGroupID()
                : "";

        Task newTask = new Task(title, description, selectedDate, false, groupID);
        currentUser.addPersonalTask(newTask);
        groupManager.saveDataToFile(currentUser);

        newTaskTextField.clear();
        newTaskDescriptionField.clear();
        dueDate.setValue(null);
        statusLabel.setText("Task added!");

        refreshDisplay();
    }

    @FXML
    public void backButtonPressed(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("group-screen.fxml"));
            Scene scene = new Scene(loader.load());

            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            stage.setTitle("Group Screen");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            statusLabel.setText("Unable to return to group screen.");
            e.printStackTrace();
        }
    }

    @FXML
    public void logOutButtonPressed(ActionEvent event) {
        LoginController.setCurrentUser(null);
        if (groupManager != null) {
            groupManager.clearSessionData();
        }

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(ThinIceApplication.class.getResource("login-screen.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 376, 432);

            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            stage.setTitle("Log In");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            statusLabel.setText("Unable to log out.");
            e.printStackTrace();
        }
    }
}