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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class Person {
    private String userID;
    private String name;
    private String username;
    private final String password;
    private ArrayList<Task> tasks;

    public Person(String userID, String username, String password, String name){
        this.userID = userID;
        this.username = username;
        this.password = password;
        this.name = name;
        tasks = new ArrayList<Task>();
    }

    public static Person logIn(String username, String password){
        try {
            File directory = new File("./data/users");

            //make sure it exists
            if(!directory.exists() || !directory.isDirectory()){
                throw new IOException("Invalid directory.");
            }

            //create our list of files
            File[] files = directory.listFiles();

            //make sure we've got the right directory
            if(files == null){
                throw new IOException("No files in directory.");
            }

            //then look through the files and load the person
            for (File file : files){
                Scanner scnr = new Scanner(file);
                String line = scnr.nextLine();
                String[] items = line.split(",");

                //find out if the person is real
                if(items[1].equals(username) && items[2].equals(password)){

                    //small success message for the person
                    System.out.println("Good news, person exists");

                    //make them real
                    Person person = person = new Person(items[0], items[1], items[2], items[3]);

                    // add all the tasks. time!
                    while(scnr.hasNext()){
                        line = scnr.nextLine();
                        if(line.trim().isEmpty()) continue;
                        items = line.split(",", -1); // use -1 to keep empty fields

                        // parsing the date
                        String dateString = items[2];
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
                        LocalDate date = LocalDate.parse(dateString, formatter);

                        // safely handle missing groupID if it's an older task file
                        String groupID = (items.length > 4 && items[4] != null) ? items[4] : "";

                        // adding the task to the person's list
                        Task task = new Task(items[0], items[1], date, Boolean.parseBoolean(items[3]), groupID);
                        person.addPersonalTask(task);
                    }

                    return person;
                }
            }

        } catch(IOException e){
            System.out.println("ERROR: " + e.getMessage());
        }


        return null; //this signifies there is no user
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

    public double calculateCompletion(String groupID){
        int totalTasks = 0;
        int completeTasks = 0;

        for(Task task : tasks){
            if(task.getGroupID().trim().equals(groupID)){ //check the group we are assessing is right
                totalTasks++; //increment total tasks for that group
                if(task.isComplete()){
                    completeTasks++; //increment total complete tasks
                }
            }
        }

        if(totalTasks == 0) return 0;

        double decimalValue = (double)completeTasks/totalTasks;

        return decimalValue;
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
        //randomly generate a series of 3 characters and 3 numbers
        Random random = new Random();
        for(int i = 0; i < 3; i++){
            char newChar = (char)('A' + random.nextInt(26));
            uID += newChar;
        }
        for(int i = 0; i < 3; i++){
            int newInt = (random.nextInt(10));
            uID += newInt;
        }
        //TODO: check to make sure the userID doesn't exist, if it does try again
        this.userID = uID;
    }
}
