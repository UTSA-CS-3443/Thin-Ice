/**
 * Represents a task that must be completed, with attributes and methods to name, describe, date, and mark the completion of the task.
 * Attributes
 * - name: String
 * - description: String
 * - dueDate: Date
 * - complete: boolean
 * Methods
 * - Task(name: String, description: String, dueDate: Date, complete: boolean) — The constructor for a task
 * - markComplete(): void — updates the complete attribute to true
 * - markIncomplete(): void — updates the complete attribute to false
 * - toString(): String — returns a formatted String representing the Task object
 * - Other Getters and Setters
 */
package edu.utsa.cs3443.thiniceapplication.model;

import java.time.LocalDate;
import java.util.Date;

public class Task {
    /** Attributes
     * ~~
     */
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

    public void markComplete(){
        this.complete = true;
    }

    public void markIncomplete(){
        this.complete = false;
    }

    @Override
    public String toString(){
        return name + ", " + groupID + ": " + description + ", Due " + dueDate + ", " + (complete ? "Complete" : "Incomplete") + "\n";
    }

    public String getName(){
        return this.name;
    }

    public String getDescription(){
        return this.description;
    }

    public LocalDate getDueDate(){
        return this.dueDate;
    }

    public String getGroupID() {
        return groupID;
    }

    public boolean isComplete(){
        return this.complete;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public void setDueDate(LocalDate dueDate){
        this.dueDate = dueDate;
    }

    public void setGroupID(String groupID) {
        this.groupID = groupID;
    }
}
