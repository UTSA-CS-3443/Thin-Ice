package edu.utsa.cs3443.thiniceapplication.model;

import java.time.LocalDate;
import java.util.Date;

/**
 * Represents a task with a name, description, due date, group ID,
 * and completion status, along with status helpers, string formatting,
 * and getters and setters.
 */

public class Task {

    private String name;
    private String description;
    private LocalDate dueDate;
    private boolean complete;
    private String groupID;

    public Task(String name, String description, LocalDate dueDate, boolean complete, String groupID){
        this.name = name;
        this.description = description;
        this.dueDate = dueDate;
        this.groupID = groupID;
        this.complete = complete;
    }

    /**
     * Marks this task as completed.
     */
    public void markComplete(){
        this.complete = true;
    }

    /**
     * Marks this task as not completed.
     */
    public void markIncomplete(){
        this.complete = false;
    }

    /**
     * Returns a formatted string summary of this task.
     *
     * @return task details including name, group ID, description, due date, and completion status
     */
    @Override
    public String toString(){
        return name + ", " + groupID + ": " + description + ", Due " + dueDate + ", " + (complete ? "Complete" : "Incomplete") + "\n";
    }

    /**
     * Returns the task's name.
     *
     * @return the task name
     */
    public String getName(){
        return this.name;
    }

    /**
     * Returns the task's description.
     *
     * @return the task description
     */
    public String getDescription(){
        return this.description;
    }

    /**
     * Returns the task's due date.
     *
     * @return the due date
     */
    public LocalDate getDueDate(){
        return this.dueDate;
    }

    /**
     * Returns the ID of the group this task belongs to.
     *
     * @return the group ID
     */
    public String getGroupID() {
        return groupID;
    }

    /**
     * Checks whether this task is complete.
     *
     * @return true if the task is complete, false otherwise
     */
    public boolean isComplete(){
        return this.complete;
    }

    /**
     * Updates the task's name.
     *
     * @param name the new task name
     */
    public void setName(String name){
        this.name = name;
    }

    /**
     * Updates the task's description.
     *
     * @param description the new task description
     */
    public void setDescription(String description){
        this.description = description;
    }

    /**
     * Updates the task's due date.
     *
     * @param dueDate the new due date
     */
    public void setDueDate(LocalDate dueDate){
        this.dueDate = dueDate;
    }

    /**
     * Updates the group ID associated with this task.
     *
     * @param groupID the new group ID
     */
    public void setGroupID(String groupID) {
        this.groupID = groupID;
    }
}
