/**
 * Represents an individual user within the application and manages their unique identification credentials, task lists, group associations, and file serialization.
 * 	Attributes
 * - userID: String
 * - name: String
 * - username: String
 * - password: String {read_only}
 * - tasks: ArrayList<Task>
 * Methods
 * - person(userID: String, name: String, username: String, password: String) - parameterized constructor to initialize a new person with complete credentials
 * - Person() - default constructor, instantiation an empty person object
 * - updateProfile(name: String, username: String) - updates the user’s name and username info
 * - completeTask(task: Task): boolean - marks a specified task as complete, returns a boolean status indicator
 * - calculateCompletion(): double - calculates and returns user’s task completion progress as percent or decimal, based on the percentage of tasks within the list marked complete
 * - joinGroup(group: Group) - adds user to a specified group
 * - leaveGroup(group: Group) - removes user from a specified group
 * - addPersonalTask(task: Task) - adds new task to users personal task list
 * - isMemberOf(group: Group): boolean - checks and returns whether the user belongs to specified group
 * - toString(): String - returns a formatted string representation of the person object
 * - Getters and Setters
 */

package edu.utsa.cs3443.thiniceapplication.model;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

public class Person {
    private String userID;
    private String name;
    private String username;
    private final String password;
    private ArrayList<Task> tasks;

    public Person(String userID, String name, String username, String password){
        this.userID = userID;
        this.name = name;
        this.username = username;
        this.password = password;
        tasks = new ArrayList<Task>();
    }


    public void updateProfile(String name, String username){
        if(name != null && !name.isEmpty()) {
            this.name = name;
        }
        if(username != null && !username.isEmpty()) {
            this.username = username;
        }
    }

    public void completeTask(Task task){
        task.markComplete();
    }

    public double calculateCompletion(){
        int totalTasks = tasks.size();
        int completeTasks = 0;

        for(Task task : tasks){
            if(task.isComplete()){
                completeTasks++;
            }
        }

        double decimalValue = (double)completeTasks/totalTasks;

        return decimalValue;
    }

    public void joinGroup(Group group){
        group.addMember(this);
    }

    public void leaveGroup(Group group){
        if(isMemberOf(group)){
            group.removeMember(this);
        }
    }

    public void addPersonalTask(Task task){
        tasks.add(task);
    }

    public boolean isMemberOf(Group group){
        for(Person member : group.getMembers()){
            if(member == this){
                return true;
            }
        }

        return false;
    }

    @Override
    //maybe no password reveal
    public String toString(){
        return userID + ": " + username + ", " + name + "Tasks: " + tasks;
    }

    public String getUserID(){
        return this.userID;
    }
    public String getName(){
        return this.name;
    }
    public String getUsername(){
        return this.username;
    }
    public String getPassword(){
        return this.password;
    }
    public ArrayList<Task> getTasks(){
        return this.tasks;
    }

    public void setUserID(String userID){
        this.userID = userID;
    }
    public void setName(String name){
        this.name = name;
    }
    public void setUsername(String username){
        this.username = username;
    }
    public void setTasks(ArrayList<Task> tasks){
        this.tasks = tasks;
    }




    //NOTE HI: I'm not sure if this should go in another
    public void generateUserID(){
        String uID = "u";
        for(int i = 1; i <= 6; i++){
            uID += (int)(Math.random()*10);
        }
        //TODO: check to make sure the userID doesn't exist, if it does try again
        this.userID = uID;
    }
}
