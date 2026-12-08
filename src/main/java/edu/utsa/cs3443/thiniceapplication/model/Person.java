package edu.utsa.cs3443.thiniceapplication.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * Represents a user in the application with profile credentials, personal tasks,
 * login loading, group membership checks, and user ID generation.
 */
public class Person {
    private String userID;
    private String name;
    private String username;
    private final String password;
    private ArrayList<Task> tasks;

    /**
     * Creates a user with the given ID, username, password, and display name,
     * and initializes an empty task list.
     *
     * @param userID   user's ID
     * @param username user's login username
     * @param password user's password
     * @param name     user's display name
     */
    public Person(String userID, String username, String password, String name){
        this.userID = userID;
        this.username = username;
        this.password = password;
        this.name = name;
        tasks = new ArrayList<Task>();
    }

    /**
     * Finds a matching user file under {@code ./data/users}, loads the user's
     * profile and tasks, and returns the {@link Person}, or {@code null} if not
     * found.
     *
     * @param username login username to match
     * @param password login password to match
     * @return loaded {@link Person} if credentials match, otherwise {@code null}
     */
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

    /**
     * Updates the user's name and/or username when non-null and non-empty values
     * are provided.
     *
     * @param name     new display name
     * @param username new username
     */
    public void updateProfile(String name, String username){
        if(name != null && !name.isEmpty()) {
            this.name = name;
        }
        if(username != null && !username.isEmpty()) {
            this.username = username;
        }
    }

    /**
     * Marks the given task as complete.
     *
     * @param task task to mark complete
     */
    public void completeTask(Task task){
        task.markComplete();
    }

    /**
     * Returns the completion ratio for tasks matching the given group ID, or
     * {@code 0} if there are no matching tasks.
     *
     * @param groupID group ID to filter tasks by
     * @return completed tasks divided by total tasks for the group
     */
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

    /**
     * Adds a task to the user's task list.
     *
     * @param task task to add
     */
    public void addPersonalTask(Task task){
        tasks.add(task);
    }

    /**
     * Checks whether this user is in the given group's member list.
     *
     * @param group group to check membership for
     * @return {@code true} if this user is a member, otherwise {@code false}
     */
    public boolean isMemberOf(Group group){
        for(Person member : group.getMembers()){
            if(member == this){
                return true;
            }
        }

        return false;
    }

    /**
     * Returns a string summary of the user's ID, username, name, and tasks.
     *
     * @return formatted string representation of the user
     */
    @Override
    //maybe no password reveal
    public String toString(){
        return userID + ": " + username + ", " + name + "Tasks: " + tasks;
    }

    /**
     * Returns the user's ID.
     *
     * @return user ID
     */
    public String getUserID(){
        return this.userID;
    }

    /**
     * Returns the user's display name.
     *
     * @return display name
     */
    public String getName(){
        return this.name;
    }

    /**
     * Returns the user's username.
     *
     * @return username
     */
    public String getUsername(){
        return this.username;
    }

    /**
     * Returns the user's password.
     *
     * @return password
     */
    public String getPassword(){
        return this.password;
    }

    /**
     * Returns the user's list of tasks.
     *
     * @return list of tasks
     */
    public ArrayList<Task> getTasks(){
        return this.tasks;
    }

    /**
     * Sets the user's ID.
     *
     * @param userID new user ID
     */
    public void setUserID(String userID){
        this.userID = userID;
    }

    /**
     * Sets the user's display name.
     *
     * @param name new display name
     */
    public void setName(String name){
        this.name = name;
    }

    /**
     * Sets the user's username.
     *
     * @param username new username
     */
    public void setUsername(String username){
        this.username = username;
    }

    /**
     * Replaces the user's task list.
     *
     * @param tasks new list of tasks
     */
    public void setTasks(ArrayList<Task> tasks){
        this.tasks = tasks;
    }

    //NOTE HI: I'm not sure if this should go in another
    /**
     * Generates a random ID starting with {@code u} followed by 3 uppercase
     * letters and 3 digits, and assigns it to {@code userID}.
     */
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