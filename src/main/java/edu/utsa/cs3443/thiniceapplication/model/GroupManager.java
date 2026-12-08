/**
 *Manages user and group state, CSV persistence, group membership, and
 * personal/group tasks for the Thin Ice application.
 *
 * @authors Becca, Arlyssia
 */
package edu.utsa.cs3443.thiniceapplication.model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class GroupManager {

    //important attributes
    private Person currentUser;
    private Group currentGroup;
    private ArrayList<Group> groups;

    /**
     * Constructs a new GroupManager with no active user or group and an
     * empty list of groups.
     * Called primarily in the CreateAccount/LoginControllers to start the session
     */
    public GroupManager(){
        this.currentUser = null;
        this.currentGroup = null;
        this.groups = new ArrayList<Group>();
    }

    /**
     * Clears the active group, active user, and loaded groups list for the
     * current session.
     */
    public void clearSessionData(){
        this.currentGroup = null;
        this.currentUser = null;
        this.groups = null;
    }

    /**
     * Loads a Group from a CSV file, including its metadata, member
     * users, and milestones.
     * Catches exceptions within the code
     *
     * @param file, the CSV file containing group data
     * @return Group, the populated Group, or null if loading fails or
     *         the file is empty
     */
    public Group loadGroupFromFile(File file){

        try(Scanner scnr = new Scanner(file)){
            //get the specific group
            if(!scnr.hasNextLine()) return null;
            String line = scnr.nextLine();
            String[] items = line.split(",");
            Group group = new Group(items[0], items[1]);

            //add the users
            line = scnr.hasNextLine() ? scnr.nextLine() : "";
            items = line.split(",");
            for(String uID : items) {
                //check against the user not existing in files
                if(uID.trim().isEmpty()) continue;
                Person user = findUser(uID);

                if(user != null) group.addMember(user);

            }

            //then add the milestones
            while(scnr.hasNextLine()){
                line = scnr.nextLine();
                if(line.trim().isEmpty()) continue;
                group.addMilestone(createTaskFromLine(line, group.getGroupID()));
            }

            //return the group
            return group;


        } catch (IOException | RuntimeException e){
            System.out.println("Could not get specific group: " + e.getMessage());
        }

        return null;
    }

    /**
     * Finds and constructs a Person matching the given user ID from
     * user CSV files, including their personal tasks.
     *
     * @param uID the user ID to search for
     * @return Person, the matching Person, or null if not found or an
     *         error occurs
     */
    public Person findUser(String uID){
        uID = uID.trim();

        if(currentUser != null && uID.equals(currentUser.getUserID())){
            return currentUser;

        }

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

            //search through the files for the userID
            for(File file : files) {
                Scanner scnr = new Scanner(file);
                String line = scnr.nextLine();
                String[] items = line.split(",");


                //generate the person and return them
                if (uID.equals(items[0].trim())) {

                    //make them real
                    Person person = new Person(items[0], items[1], items[2], items[3]);

                    //add all the tasks. time!
                    //now we get the tasks
                    while (scnr.hasNextLine()) {
                        line = scnr.nextLine();
                        if(line.trim().isEmpty()) continue;
                        person.addPersonalTask(createTaskFromLine(line));
                    }
                    return person;
                }
            }

        } catch (IOException e){
            System.out.println("Error loading person: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates all groups the user is a part of
     * by scanning group CSV files and adding every
     * group that the current user belongs to.
     */
    public void findAllUserGroups(){
        groups = new ArrayList<Group>();
        //if there is no user, don't try to find the group
        if(currentUser == null){
            return;
        }

        //otherwise, go looking
        else{
            try {
                File directory = new File("./data/groups");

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

                //then look through the files and add all the groups the user is a part of
                for (File file : files){
                    if(!file.isFile() || !file.getName().endsWith(".csv")) continue;
                    Group group = loadGroupFromFile(file);
                    if(group != null && currentUser.isMemberOf(group)){
                        addGroup(group);
                    }
                }

            } catch(IOException e){
                System.out.println("ERROR getting groups: " + e.getMessage());
            }
        }

    }

    /**
     * Adds a group to the manager's in-memory list of groups.
     *
     * @param group the group to add
     */
    public void addGroup(Group group){
        groups.add(group);
    }

    /**
     * Adds a milestone task to a group and updates the group's CSV file appropriately.
     *
     * @param group the target group
     * @param milestone the milestone task to add
     * @return true if saving the group succeeded, false
     *         otherwise
     */
    public boolean addMilestone(Group group, Task milestone){
        group.addMilestone(milestone);
        if(saveDataToFile(group)){
            return true;
        }
        else return false;
    }

    /**
     * Marks a milestone task as complete within a group and updates the group's CSV file appropriately
     *
     * @param group the target group
     * @param milestone the milestone task to complete
     * @return true if saving the group succeeded, false
     *         otherwise
     */
    public boolean completeMilestone(Group group, Task milestone){
        group.completeMilestone(milestone);
        if(saveDataToFile(group)){
            return true;
        }
        else return false;
    }

    /**
     * Removes a milestone task from a group and updates the group's CSV file appropriately
     *
     * @param group the target group
     * @param milestone the milestone task to remove
     * @return true if saving the group succeeded, false
     *         otherwise
     */
    public boolean removeMilestone(Group group, Task milestone){
        group.removeMilestone(milestone);
        if(saveDataToFile(group)){
            return true;
        }
        else return false;
    }

    /**
     * Marks a completed milestone task as incomplete within a group and
     * updates the group's CSV file appropriately
     *
     * @param group the target group
     * @param milestone the milestone task to undo
     * @return true if saving the group succeeded, false
     *         otherwise
     */
    public boolean incompleteMilestone(Group group, Task milestone){
        group.undoMilestone(milestone);
        if(saveDataToFile(group)){
            return true;
        }
        else return false;
    }

    /**
     * Saves a user's current task state to their user CSV file.
     *
     * @param user the user whose tasks should be saved
     */
    public void completeTask(Person user){
        saveDataToFile(user);
    }

    /**
     * Adds a personal task to a user and updates the CSV file.
     *
     * @param user the user receiving the task
     * @param task the task to add
     */
    public void addTask(Person user, Task task){
        user.addPersonalTask(task);
        saveDataToFile(user);
    }

    /**
     * Removes a task from a user's task list and saves the user's data to
     * the CSV file.
     *
     * @param user the user whose task is being removed
     * @param task the task to remove
     */
    public void removeTask(Person user, Task task){
        user.getTasks().remove(task);
        saveDataToFile(user);
    }

    /**
     * Updates a user's profile name and username and saves the user's data to
     * the CSV file.
     *
     * @param user the user whose profile is being updated
     * @param newName the new display name
     * @param newUsername the new username
     */
    public void updateProfile(Person user, String newName, String newUsername){
        user.updateProfile(newName, newUsername);
        saveDataToFile(user);
    }

    /**
     * Adds a member to a group and saves the updated group data to the CSV file.
     *
     * @param group the group to join
     * @param member the user being added to the group
     */
    public void addMemberToGroup(Group group, Person member){
        group.addMember(member);
        saveDataToFile(group);
    }

    /**
     * Removes a member from a group, deletes tasks belonging to that group from
     * the member's task list, and saves both the group and member files.
     *
     * @param group the group to leave
     * @param member the user being removed from the group
     */
    public void removeMemberFromGroup(Group group, Person member){
        group.removeMember(member);
        saveDataToFile(group);

        //remove tasks associated with the group member
        //going backwards to avoid indexing issues
        for(int i = member.getTasks().size()-1; i >= 0; i--){
            if(member.getTasks().get(i).getGroupID().equals(group.getGroupID())){
                member.getTasks().remove(member.getTasks().get(i));
            }
        }
        saveDataToFile(member);
    }


    /**
     * Checks whether a group CSV file exists for the given group ID.
     *
     * @param gID the group ID to check
     * @return true if the corresponding group file exists, false
     *         otherwise
     */
    public boolean doesGroupExist(String gID){
        //get the desired filename
        gID = gID.trim();
        String targetFile = gID + ".csv";

        //time to check
        try {
            File directory = new File("./data/groups");

            //make sure it exists
            if (!directory.exists() || !directory.isDirectory()) {
                throw new IOException("Invalid directory.");
            }

            //create our list of files
            File[] files = directory.listFiles();

            //make sure we've got the right directory
            if (files == null) {
                throw new IOException("No files in directory.");
            }

            //check to see if the group exists
            for(File file : files){
                if(file.getName().equals(targetFile)){
                    return true;
                }
            }

        } catch (IOException e){
            System.out.println("ERROR finding groups: " + e.getMessage());
        }

        //if we never returned true, we must be false
        return false;
    }

    /**
     * Checks whether any group CSV file defines a group with the given name.
     *
     * @param gName the group name to check
     * @return true if a group with that name exists, false
     *         otherwise
     */
    public boolean doesGroupExistFromName(String gName){
        //get the desired filename
        gName = gName.trim();

        //time to check
        try {
            File directory = new File("./data/groups");

            //make sure it exists
            if (!directory.exists() || !directory.isDirectory()) {
                throw new IOException("Invalid directory.");
            }

            //create our list of files
            File[] files = directory.listFiles();

            //make sure we've got the right directory
            if (files == null) {
                throw new IOException("No files in directory.");
            }

            //check to see if the group exists by name
            for(File file : files){
                Scanner scnr = new Scanner(file);
                String line = scnr.nextLine();
                String[] items = line.split(",");
                if(items[1].equals(gName)){
                    return true;
                }
            }

        } catch (IOException e){
            System.out.println("ERROR finding groups: " + e.getMessage());
        }

        //if we never returned true, we must be false
        return false;
    }

    /**
     * Creates a new user with a generated ID, writes their record to a new
     * user CSV file, and sets them as the current user.
     *
     * @param username the new user's login username
     * @param password the new user's password
     * @param name the new user's display name
     */
    public void registerNewUser(String username, String password, String name){
        Person newUser = new Person(null, username, password, name);
        newUser.generateUserID();

        //create the new file based on these details
        try {
            File file = new File("./data/users/" + newUser.getUserID() + ".csv");
            file.createNewFile();
            FileWriter fw = new FileWriter(file);

            //write the new information to the new file
            fw.append(newUser.getUserID() + "," + newUser.getUsername() + "," + newUser.getPassword() + "," + newUser.getName());
            fw.close();
        }
        catch(IOException e){
            System.out.println("Unable to create new user's file: " + e.getMessage());
        }

        currentUser = newUser;

    }


    /**
     * Given a name, creates a new Group with a that name
     * and a generated ID starting with 'g'
     * followed by three uppercase letters and three digits.
     *
     * @param name the name of the new group
     * @return the newly instantiated Group
     */
    public Group makeNewGroup(String name) {
        String gID = "g";

        //randomly generate a series of 3 characters and 3 numbers
        Random random = new Random();
        for(int i = 0; i < 3; i++){
            char newChar = (char)('A' + random.nextInt(26));
            gID += newChar;
        }
        for(int i = 0; i < 3; i++){
            int newInt = (random.nextInt(10));
            gID += newInt;
        }

        return new Group(gID, name);
    }

    /**
     * Creates a new CSV file for the given group under ./data/groups and
     * writes its initial group and member data if the file does not already exist.
     *
     * @param group the group to persist to a new CSV file
     * @return true if the new file was created and written, or false
     *         if a file with that group ID already exists
     * @throws IOException if creating or writing to the group file fails
     */
    public boolean createNewGroupInFiles(Group group) throws IOException{
        File groupFile = new File("./data/groups",(group.getGroupID() + ".csv"));
        if(groupFile.createNewFile()){ //if it succeeds, write to the file
            FileWriter fw = new FileWriter(groupFile);
            fw.write(convertGroupToLines(group));
            fw.close();
            return true;
        }
        else{
            return false;
        }

    }

    /**
     * Writes a user's profile line and personal tasks to their CSV file.
     *
     * @param person the user whose data should be written
     */
    private void saveDataToFile(Person person){
        try{
            String filePath = "./data/users/" + person.getUserID() + ".csv";
            File file = new File(filePath);
            if(!file.exists()){
                throw new IOException("User file does not exist.");
            }
            //clear the file
            FileWriter fw = new FileWriter(filePath);
            fw.write("");

            //write the lines
            fw.write(convertPersonToLines(person));
            for(Task task : person.getTasks()){
                fw.write(convertTaskToLine(task));
            }
            fw.close();

        } catch(IOException e){
            System.out.println("Issue writing to " + person.getUserID() + "'s file: " + e.getMessage());
        }
    }

    /**
     * Writes a group's header, member IDs, and milestones to its CSV file.
     *
     * @param group the group whose data should be written
     * @return true if the file was written successfully, false
     *         if group is null or an error occurs
     */
    private boolean saveDataToFile(Group group){
        if(group == null) return false;
        try{
            String filePath = "./data/groups/" + group.getGroupID() + ".csv";
            File file = new File(filePath);
            if(!file.exists()){
                throw new IOException("Group file does not exist.");
            }
            //write the lines
            StringBuilder data = new StringBuilder(convertGroupToLines(group));
            for(Task task : group.getMilestones()){
                data.append(convertTaskToLine(task));
            }
            try(FileWriter fw = new FileWriter(filePath)){
                fw.write(data.toString());
            }
            System.out.println("Group saved successfully: " + group.getGroupID());
            return true;

        } catch(IOException | RuntimeException e){
            System.out.println("Issue writing to " + group.getGroupID() + "'s file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Formats a Person as a single CSV line.
     *
     * @param person the user to format
     * @return the formatted CSV line ending with a newline
     */
    private String convertPersonToLines(Person person){
        return person.getUserID() + "," + person.getUsername() + "," + person.getPassword() + "," + person.getName() + "\n";
    }

    /**
     * Formats a Task as a single CSV line with date format MM/dd/yyyy
     *
     * @param task the task to format
     * @return the formatted CSV line ending with a newline
     */
    private String convertTaskToLine(Task task){
        return task.getName()+","+task.getDescription() + "," + task.getDueDate().format(DateTimeFormatter.ofPattern("MM/dd/yyyy")) +"," + task.isComplete() + "," + (task.getGroupID() == null ? "" : task.getGroupID()) + "\n";
    }

    /**
     * Formats a Group's header and member user IDs into CSV lines.
     *
     * @param group the group to format
     * @return the formatted CSV lines for the group header and members
     */
    private String convertGroupToLines(Group group){
        String members = "";
        for(int i = 0; i < group.getMembers().size(); i++){
            if(group.getMembers().get(i) == null) {
                continue;
            }
            members += (group.getMembers().get(i).getUserID());

            //keeping it all consistent
            if(i == group.getMembers().size() - 1){
                members += "\n";
            }
            else{
                members += ",";
            }
        }
        return group.getGroupID()+"," + group.getName() + "\n" + members;
    }

    /**
     * Parses a CSV line into a Task with an empty default group ID.
     * (meant for user's general tasks that are not associated with any group)
     *
     * @param line the CSV line representing a task
     * @return the parsed Task
     */
    private Task createTaskFromLine(String line){
        return createTaskFromLine(line, "");
    }

    /**
     * Parses a CSV line into a Task, using a default group ID if no
     * group ID field is present on the line.
     *
     * @param line the CSV line representing a task
     * @param defaultGroupID fallback group ID when the CSV line omits or leaves
     *                       the group ID blank
     * @return the parsed Task
     * @throws IllegalArgumentException if the line has fewer than four comma-separated fields
     */
    private Task createTaskFromLine(String line, String defaultGroupID) throws IllegalArgumentException{
        //System.out.println(line);
        String[] items = line.split(",", -1);
        if(items.length < 4) throw new IllegalArgumentException("Invalid task data: " + line);

        //parsing the date
        String dateString = items[2];
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        LocalDate date = LocalDate.parse(dateString, formatter);

        //adding the task to the person's list
        return new Task(items[0], items[1], date, Boolean.parseBoolean(items[3]), items.length > 4 && !items[4].trim().isEmpty() ? items[4] : defaultGroupID);
    }

    /**
     * Sets the currently active group.
     *
     * @param currentGroup the group to set as active
     */
    public void setCurrentGroup(Group currentGroup) {
        this.currentGroup = currentGroup;
    }

    /**
     * Sets the currently logged-in user.
     *
     * @param currentUser the user to set as active
     */
    public void setCurrentUser(Person currentUser) {
        this.currentUser = currentUser;
    }

    /**
     * Replaces the list of groups managed by this instance.
     *
     * @param groups the list of groups to store
     */
    public void setGroups(ArrayList<Group> groups) {
        this.groups = groups;
    }

    /**
     * Returns the currently active group.
     *
     * @return the current Group, or null if none is selected
     */
    public Group getCurrentGroup() {
        return currentGroup;
    }

    /**
     * Returns the currently logged-in user.
     *
     * @return the current Person, or null if no user is logged in
     */
    public Person getCurrentUser() {
        return currentUser;
    }

    /**
     * Returns the list of groups currently stored in the manager.
     *
     * @return the ArrayList<Group> of groups the user is in
     */
    public ArrayList<Group> getGroups() {
        return groups;
    }



}