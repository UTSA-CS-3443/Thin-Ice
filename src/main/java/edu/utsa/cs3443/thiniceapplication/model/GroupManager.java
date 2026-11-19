package edu.utsa.cs3443.thiniceapplication.model;

import javax.swing.*;
import java.sql.Array;
import java.util.ArrayList;

public class GroupManager {
    private Person currentUser;
    private Group currentGroup;
    private ArrayList<Group> groups;

    public GroupManager(){
        this.currentUser = null;
        this.currentGroup = null;
        this.groups = new ArrayList<Group>();
    }

    public void setCurrentGroup(Group currentGroup) {
        this.currentGroup = currentGroup;
    }

    public void setCurrentUser(Person currentUser) {
        this.currentUser = currentUser;
    }

    public Group getCurrentGroup() {
        return currentGroup;
    }

    public Person getCurrentUser() {
        return currentUser;
    }

    public void clearSessionData(){
        this.currentGroup = null;
        this.currentUser = null;
        this.groups = null;
    }

    //TODO: FILEIO STUFF BELOW THIS MARK MUST BE IMPLEMENTED

    public void loadPersonFromFile(String fileName){

    }

    public void loadGroupFromFile(String fileName){

    }

    public boolean doesGroupExist(String groupID){
        return false;
    }

    public boolean doesPersonExist(String userID){
        return false;
    }

    public void findAllGroupsAvailable(){


    }

    public void addGroup(Group group){
        groups.add(group);
    }

    public boolean authenticateUser(String username, String password){
        return false;
    }

    //this requires fileIO for adding the person to the files
    //this exception handling will need to be caught when registering a user
    public void registerNewUser(String username, String password) throws Exception{
        //this will need to check if the person exists in the files
        if(isUsernameTaken(username)){
            throw new Exception("Username taken");
        }
        Person newUser = new Person(null, null, username, password);

        //create the new file based on these details

        currentUser = newUser;

    }

    //helper IO methods
    private void saveDataToFile(Person person){

    }
    private void saveDataToFile(Group group){

    }
    private String convertPersonToLine(Person person){
        return "";
    }
    private Person convertLineToPerson(String line){
        return null;
    }
    private String convertGroupToLine(Group group){
        return "";
    }
    private Person convertLineToGroup(String line){
        return null;
    }

    private boolean isUsernameTaken(String username){
        return false;
    }




}
