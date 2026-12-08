/**
 * Controls the personal overview screen for viewing and managing the current
 * user's profile, tasks by tab, completion progress, and navigation.
 *
 * @authors Milena, Becca
 */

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
import java.util.ArrayList;
import java.util.Comparator;

public class PersonalOverviewController {

    private GroupManager groupManager;
    private Person currentUser;

    @FXML
    private TabPane taskTabPane;

    @FXML
    private Label nameLabel;

    @FXML
    private Label usernameLabel;

    @FXML
    private Label groupProgressTitleLabel;

    @FXML
    private Label groupPercentageLabel;

    @FXML
    private ProgressBar groupCompletionPercentage;

    @FXML
    private Label totalPercentageLabel;

    @FXML
    private ProgressBar totalCompletionPercentage;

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
    private Button deleteTaskButton;

    @FXML
    private Button backButton;

    @FXML
    private Button mainScreenButton;

    @FXML
    private Button logOutButton;

    @FXML
    private Label statusLabel;

    /**
     * Loads the current user and manager, sets up tab change updates, and
     * displays initial profile and task data.
     */
    @FXML
    public void initialize() {
        groupManager = LoginController.getManager();
        if (groupManager == null) {
            return;
        }

        currentUser = groupManager.getCurrentUser();
        if (currentUser == null) {
            nameLabel.setText("No User");
            return;
        }



        // Update progress bars and titles whenever the user switches tabs
        if (taskTabPane != null) {
            taskTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
                updateCompletionProgress();
            });
        }

        refreshDisplay();
    }

    /**
     * Updates profile labels, rebuilds General and group task tabs, restores
     * tab selection when possible, and refreshes progress bars.
     */
    private void refreshDisplay() {
        nameLabel.setText(currentUser.getName());
        usernameLabel.setText("@" + currentUser.getUsername());

        // Load all groups the user belongs to
        groupManager.findAllUserGroups();

        // Remember currently selected tab name if possible
        Tab previouslySelectedTab = taskTabPane.getSelectionModel().getSelectedItem();
        String selectedTabName = (previouslySelectedTab != null) ? previouslySelectedTab.getText() : null;

        taskTabPane.getTabs().clear();

        // 1. Add General / Personal tab for tasks with no groupID
        ArrayList<Task> generalTasks = new ArrayList<>();
        for (Task task : currentUser.getTasks()) {
            if (task.getGroupID() == null || task.getGroupID().trim().isEmpty()) {
                generalTasks.add(task);
            }
        }
        Tab generalTab = createGroupTaskTab("General", generalTasks, null);
        taskTabPane.getTabs().add(generalTab);

        // 2. Add a tab for each group the user is in
        if (groupManager.getGroups() != null) {
            for (Group group : groupManager.getGroups()) {
                ArrayList<Task> groupTasks = new ArrayList<>();
                for (Task task : currentUser.getTasks()) {
                    if (task.getGroupID() != null && task.getGroupID().trim().equals(group.getGroupID().trim())) {
                        groupTasks.add(task);
                    }
                }
                Tab groupTab = createGroupTaskTab(group.getName(), groupTasks, group);
                taskTabPane.getTabs().add(groupTab);

                //automatically selects the tab of the group you come from (if you came from a group)
                if(groupManager.getCurrentGroup() != null && groupManager.getCurrentGroup().getName().equals(groupTab.getText())){
                    taskTabPane.getSelectionModel().select(groupTab);
                }
                else{
                    taskTabPane.getSelectionModel().select(0);
                }
            }
        }


        // Restore previously selected tab if it still exists
        if (selectedTabName != null) {
            for (Tab tab : taskTabPane.getTabs()) {
                if (tab.getText().equals(selectedTabName)) {
                    taskTabPane.getSelectionModel().select(tab);
                    break;
                }
            }
        }

        updateCompletionProgress();
    }

    /**
     * Creates a task tab with a due-date-sorted list and checkboxes that update
     * and save task completion.
     *
     * @param tabTitle title shown on the tab
     * @param tasks    tasks to list in the tab
     * @param group    group tied to the tab, or {@code null} for General
     * @return the created tab
     */
    private Tab createGroupTaskTab(String tabTitle, ArrayList<Task> tasks, Group group) {
        ListView<Task> listView = new ListView<>();
        listView.setPrefHeight(290);
        listView.setPrefWidth(310);

        // Sort tasks by due date
        tasks.sort(Comparator.comparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder())));
        listView.getItems().setAll(tasks);

        // Configure CheckBoxListCell so checking/unchecking updates the Task and saves to file
        listView.setCellFactory(CheckBoxListCell.forListView(task -> {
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

        Tab tab = new Tab(tabTitle, listView);
        tab.setClosable(false);
        tab.setUserData(group); // Store group reference directly for precise progress tracking
        return tab;
    }

    /**
     * Updates the total progress bar and the progress bar and title for the
     * active tab.
     */
    private void updateCompletionProgress() {
        ArrayList<Task> allTasks = currentUser.getTasks();

        // 1. Update Total Progress (all tasks across all groups)
        double totalRatio = 0.0;
        if (allTasks != null && !allTasks.isEmpty()) {
            long completed = allTasks.stream().filter(Task::isComplete).count();
            totalRatio = (double) completed / allTasks.size();
        }
        int totalPercent = (int) Math.round(totalRatio * 100);
        totalCompletionPercentage.setProgress(totalRatio);
        totalPercentageLabel.setText(totalPercent + "%");

        // 2. Update Group/Tab Progress and dynamically set the title label to the group's name
        double groupRatio = 0.0;
        Tab selectedTab = taskTabPane.getSelectionModel().getSelectedItem();

        if (selectedTab != null && selectedTab.getUserData() instanceof Group) {
            Group targetGroup = (Group) selectedTab.getUserData();
            // Dynamically set title to match the tab name (e.g., "Math Club Progress")
            groupProgressTitleLabel.setText(selectedTab.getText() + " Progress");
            groupRatio = currentUser.calculateCompletion(targetGroup.getGroupID());
            groupManager.setCurrentGroup(targetGroup); //set the current group to the selected tab
        } else {
            // General tab completion
            groupProgressTitleLabel.setText("General Progress");
            if (allTasks != null) {
                long generalTotal = allTasks.stream()
                        .filter(t -> t.getGroupID() == null || t.getGroupID().trim().isEmpty())
                        .count();
                long generalCompleted = allTasks.stream()
                        .filter(t -> (t.getGroupID() == null || t.getGroupID().trim().isEmpty()) && t.isComplete())
                        .count();
                if (generalTotal > 0) {
                    groupRatio = (double) generalCompleted / generalTotal;
                }
            }
        }

        int groupPercent = (int) Math.round(groupRatio * 100);
        groupCompletionPercentage.setProgress(groupRatio);
        groupPercentageLabel.setText(groupPercent + "%");
    }

    /**
     * Updates the user's name and/or username, saves to file, clears input
     * fields, and refreshes the screen.
     */
    @FXML
    public void editUserButtonPressed() {
        if (currentUser == null) return;

        String newName = editNameTextField.getText().trim();
        String newUsername = editUsernameTextField.getText().trim();

        if (newName.isEmpty() && newUsername.isEmpty()) {
            statusLabel.setText("Enter a new name or username first.");
            return;
        }

        if (newName.contains(",") || newUsername.contains(",")) {
            statusLabel.setText("Please do not use commas.");
            return;
        }

        groupManager.updateProfile(currentUser, newName, newUsername);


        editNameTextField.clear();
        editUsernameTextField.clear();
        statusLabel.setText("Profile updated!");
        refreshDisplay();
    }

    /**
     * Saves task changes to file, updates progress bars, and shows a status
     * message.
     */
    @FXML
    public void taskChecked() {
        if (currentUser == null) return;
        groupManager.completeTask(currentUser);
        updateCompletionProgress();
        statusLabel.setText("Task status saved!");
    }

    /**
     * Adds a new task for the active tab, saves to file, resets input fields,
     * and refreshes the display.
     */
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

        // Determine groupID based on whichever tab is currently selected
        String groupID = "";
        Tab selectedTab = taskTabPane.getSelectionModel().getSelectedItem();
        if (selectedTab != null && selectedTab.getUserData() instanceof Group) {
            Group selectedGroup = (Group) selectedTab.getUserData();
            groupID = selectedGroup.getGroupID();
        }

        Task newTask = new Task(title, description, selectedDate, false, groupID);
        groupManager.addTask(currentUser, newTask);

        newTaskTextField.clear();
        newTaskDescriptionField.clear();
        dueDate.setValue(null);
        statusLabel.setText("Task added!");

        refreshDisplay();
    }

    /**
     * Deletes the selected task from the active tab, saves to file, and
     * refreshes the display.
     */
    @FXML
    public void deleteTaskPressed() {
        if (currentUser == null) return;

        Tab selectedTab = taskTabPane.getSelectionModel().getSelectedItem();
        if (selectedTab == null) return;

        ListView<Task> activeListView = (ListView<Task>) selectedTab.getContent();
        Task selectedTask = activeListView.getSelectionModel().getSelectedItem();

        if (selectedTask == null) {
            statusLabel.setText("Select a task from the list to delete.");
            return;
        }

        groupManager.removeTask(currentUser, selectedTask);

        refreshDisplay();
        statusLabel.setText("Task deleted!");
    }

    /**
     * Opens the group overview screen if a current group is available.
     *
     * @param event button click event
     */
    @FXML
    public void backButtonPressed(ActionEvent event) {
        try {
            //if there is no group at all to go to, then return
            if(groupManager.getGroups() == null || groupManager.getGroups().isEmpty()){
                statusLabel.setText("No group to return to. Join one.");
                return;
            }
            //send the user to the first group if there is no group
            if(groupManager.getCurrentGroup() == null && groupManager.getGroups() != null){
                groupManager.setCurrentGroup(groupManager.getGroups().get(0));
            }
            FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("group-screen.fxml"));
            Scene scene = new Scene(loader.load(), 800, 500);

            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            stage.setTitle("Group Overview");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            statusLabel.setText("Unable to return to group screen.");
            e.printStackTrace();
        }
    }

    /**
     * Opens the main screen.
     *
     * @param event button click event
     */
    @FXML
    public void mainScreenButtonPressed(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(ThinIceApplication.class.getResource("main-screen.fxml"));
            Scene scene = new Scene(loader.load(), 800, 500);

            Node node = (Node) event.getSource();
            Stage stage = (Stage) node.getScene().getWindow();

            stage.setTitle("Main Screen");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            statusLabel.setText("Unable to open main screen.");
            e.printStackTrace();
        }
    }

    /**
     * Clears session and user data and returns to the login screen.
     *
     * @param event button click event
     */
    @FXML
    public void logOutButtonPressed(ActionEvent event) {
        LoginController.setCurrentUser(null);
        if (groupManager != null) {
            groupManager.clearSessionData();
        }

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(ThinIceApplication.class.getResource("login-screen.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 376, 281);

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