package edu.utsa.cs3443.thiniceapplication.model;

import javax.swing.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Array;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class GroupManager {
    private Person currentUser;
    private Group currentGroup;
    private ArrayList<Group> groups;

    public GroupManager(){
        this.currentUser = null;
        this.currentGroup = null;
        this.groups = new ArrayList<Group>();
    }


    public void clearSessionData(){
        this.currentGroup = null;
        this.currentUser = null;
        this.groups = null;
    }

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

    public Person findUser(String uID){
        uID = uID.trim();

        //TODO: if the user is the current person, return the current person (something not right)
        if(currentUser != null && uID.equals(currentUser.getUserID())){
            System.out.println("Found current user");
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
                    System.out.println("Found different user.");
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

    public void addGroup(Group group){
        groups.add(group);
    }

    public boolean addMilestone(Group group, Task milestone){
        group.addMilestone(milestone);
        if(saveDataToFile(group)){
            return true;
        }
        else return false;
    }

    public boolean completeMilestone(Group group, Task milestone){
        group.completeMilestone(milestone);
        if(saveDataToFile(group)){
            return true;
        }
        else return false;
    }

    public boolean removeMilestone(Group group, Task milestone){
        group.removeMilestone(milestone);
        if(saveDataToFile(group)){
            return true;
        }
        else return false;
    }

    public boolean incompleteMilestone(Group group, Task milestone){
        group.undoMilestone(milestone);
        if(saveDataToFile(group)){
            return true;
        }
        else return false;
    }

    public void completeTask(Person user){
        saveDataToFile(user);
    }

    public void addTask(Person user, Task task){
        user.addPersonalTask(task);
        saveDataToFile(user);
    }

    public void removeTask(Person user, Task task){
        user.getTasks().remove(task);
        saveDataToFile(user);
    }

    public void updateProfile(Person user, String newName, String newUsername){
        user.updateProfile(newName, newUsername);
        saveDataToFile(user);
    }

    //method to add a member to the group and save the data to a file
    public void addMemberToGroup(Group group, Person member){
        group.addMember(member);
        saveDataToFile(group);
    }

    //method to remove a member and save the data back to a file
    public void removeMemberFromGroup(Group group, Person member){
        group.removeMember(member);
        saveDataToFile(group);

        //remove tasks associated with the group member
        for(int i = member.getTasks().size()-1; i >= 0; i--){
            if(member.getTasks().get(i).getGroupID().equals(group.getGroupID())){
                member.getTasks().remove(member.getTasks().get(i));
            }
        }
        saveDataToFile(member);
    }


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

    //this exception handling will need to be caught when registering a user
    public void registerNewUser(String username, String password, String name) throws Exception{
        //this will need to check if the person exists in the files
        if(isUsernameTaken(username)){
            throw new Exception("Username taken");
        }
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
    //helper IO methods for saving person and group data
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

    //these will be helper methods for saving the data to the files
    private String convertPersonToLines(Person person){
        return person.getUserID() + "," + person.getUsername() + "," + person.getPassword() + "," + person.getName() + "\n";
    }

    private String convertTaskToLine(Task task){
        return task.getName()+","+task.getDescription() + "," + task.getDueDate().format(DateTimeFormatter.ofPattern("MM/dd/yyyy")) +"," + task.isComplete() + "," + (task.getGroupID() == null ? "" : task.getGroupID()) + "\n";
    }

    public String convertGroupToLines(Group group){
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

    private Task createTaskFromLine(String line){
        return createTaskFromLine(line, "");
    }

    private Task createTaskFromLine(String line, String defaultGroupID){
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

    private boolean isUsernameTaken(String username){
        return false;
    }

    //getters and setters
    public void setCurrentGroup(Group currentGroup) {
        this.currentGroup = currentGroup;
    }

    public void setCurrentUser(Person currentUser) {
        this.currentUser = currentUser;
    }

    public void setGroups(ArrayList<Group> groups) {
        this.groups = groups;
    }

    public Group getCurrentGroup() {
        return currentGroup;
    }

    public Person getCurrentUser() {
        return currentUser;
    }

    public ArrayList<Group> getGroups() {
        return groups;
    }



}