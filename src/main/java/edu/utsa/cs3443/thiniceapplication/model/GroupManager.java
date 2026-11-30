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

    private Person currentUser;
    private Group currentGroup;
    private ArrayList<Group> groups;

    public GroupManager() {
        this.currentUser = null;
        this.currentGroup = null;
        this.groups = new ArrayList<>();
    }

    public void clearSessionData() {
        this.currentGroup = null;
        this.currentUser = null;
        this.groups = new ArrayList<>();
    }

    public Group loadGroupFromFile(File file) {

        try (Scanner scnr = new Scanner(file)) {

            if (!scnr.hasNextLine()) {
                return null;
            }

            String line = scnr.nextLine();
            String[] items = line.split(",", -1);

            Group group = new Group(items[0], items[1]);

            // Load group members.
            if (scnr.hasNextLine()) {

                line = scnr.nextLine();
                items = line.split(",");

                for (String uID : items) {

                    if (uID.trim().isEmpty()) {
                        continue;
                    }

                    Person user = findUser(uID);

                    if (user != null) {
                        group.addMember(user);
                    }
                }
            }

            // Load group milestones.
            while (scnr.hasNextLine()) {

                line = scnr.nextLine();

                if (line.trim().isEmpty()) {
                    continue;
                }

                Task task = createTaskFromLine(
                        line, group.getGroupID()
                );

                group.addMilestone(task);
            }

            return group;

        } catch (IOException | RuntimeException e) {

            System.out.println(
                    "Could not get specific group: "
                            + e.getMessage()
            );
        }

        return null;
    }

    public Person findUser(String uID) {

        uID = uID.trim();

        if (currentUser != null
                && uID.equals(currentUser.getUserID())) {

            System.out.println("Found current user");

            return currentUser;
        }

        try {

            File directory = new File("./data/users");

            if (!directory.exists()
                    || !directory.isDirectory()) {

                throw new IOException("Invalid directory.");
            }

            File[] files = directory.listFiles();

            if (files == null) {
                throw new IOException("No files in directory.");
            }

            for (File file : files) {

                if (!file.isFile()
                        || !file.getName().endsWith(".csv")) {
                    continue;
                }

                try (Scanner scnr = new Scanner(file)) {

                    if (!scnr.hasNextLine()) {
                        continue;
                    }

                    String line = scnr.nextLine();
                    String[] items = line.split(",", -1);

                    if (uID.equals(items[0].trim())) {

                        Person person = new Person(
                                items[0],
                                items[1],
                                items[2],
                                items[3]
                        );

                        System.out.println("Found different user.");

                        while (scnr.hasNextLine()) {

                            line = scnr.nextLine();

                            if (line.trim().isEmpty()) {
                                continue;
                            }

                            person.addPersonalTask(
                                    createTaskFromLine(line)
                            );
                        }

                        return person;
                    }
                }
            }

        } catch (IOException | RuntimeException e) {

            System.out.println(
                    "Error loading person: " + e.getMessage()
            );
        }

        return null;
    }

    public void findAllUserGroups() {

        // Reset the list to prevent duplicate groups.
        groups = new ArrayList<Group>();

        if (currentUser == null) {
            return;
        }

        try {

            File directory = new File("./data/groups");

            if (!directory.exists()
                    || !directory.isDirectory()) {

                throw new IOException("Invalid directory.");
            }

            File[] files = directory.listFiles();

            if (files == null) {
                throw new IOException("No files in directory.");
            }

            for (File file : files) {

                if (!file.isFile()
                        || !file.getName().endsWith(".csv")) {
                    continue;
                }

                Group group = loadGroupFromFile(file);

                if (group != null
                        && currentUser.isMemberOf(group)) {

                    addGroup(group);
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "ERROR getting groups: " + e.getMessage()
            );
        }
    }

    public void addGroup(Group group) {

        if (groups == null) {
            groups = new ArrayList<Group>();
        }

        groups.add(group);
    }

    public void addMemberToGroup(Group group, Person member) {

        group.addMember(member);

        saveDataToFile(group);
    }

    public boolean doesGroupExist(String gID) {

        gID = gID.trim();

        String targetFile = gID + ".csv";

        try {

            File directory = new File("./data/groups");

            if (!directory.exists()
                    || !directory.isDirectory()) {

                throw new IOException("Invalid directory.");
            }

            File[] files = directory.listFiles();

            if (files == null) {
                throw new IOException("No files in directory.");
            }

            for (File file : files) {

                if (file.getName().equals(targetFile)) {
                    return true;
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "ERROR finding groups: " + e.getMessage()
            );
        }

        return false;
    }

    public boolean doesGroupExistFromName(String gName) {

        gName = gName.trim();

        try {

            File directory = new File("./data/groups");

            if (!directory.exists()
                    || !directory.isDirectory()) {

                throw new IOException("Invalid directory.");
            }

            File[] files = directory.listFiles();

            if (files == null) {
                throw new IOException("No files in directory.");
            }

            for (File file : files) {

                if (!file.isFile()
                        || !file.getName().endsWith(".csv")) {
                    continue;
                }

                try (Scanner scnr = new Scanner(file)) {

                    if (!scnr.hasNextLine()) {
                        continue;
                    }

                    String line = scnr.nextLine();
                    String[] items = line.split(",", -1);

                    if (items.length > 1
                            && items[1].equals(gName)) {

                        return true;
                    }
                }
            }

        } catch (IOException e) {

            System.out.println(
                    "ERROR finding groups: " + e.getMessage()
            );
        }

        return false;
    }

    public void registerNewUser(
            String username,
            String password
    ) throws Exception {

        if (isUsernameTaken(username)) {
            throw new Exception("Username taken");
        }

        Person newUser = new Person(
                null,
                username,
                password,
                username
        );

        newUser.generateUserID();

        try {

            File file = new File(
                    "./data/users/"
                            + newUser.getUserID()
                            + ".csv"
            );

            file.createNewFile();

            try (FileWriter fw = new FileWriter(file)) {

                fw.write(
                        newUser.getUserID() + ","
                                + newUser.getUsername() + ","
                                + newUser.getPassword() + ","
                                + newUser.getName()
                );
            }

        } catch (IOException e) {

            System.out.println(
                    "Unable to create new user's file: "
                            + e.getMessage()
            );

            throw e;
        }

        currentUser = newUser;
    }

    public Group makeNewGroup(String name) {

        String gID = "g";

        Random random = new Random();

        for (int i = 0; i < 3; i++) {

            char newChar =
                    (char) ('A' + random.nextInt(26));

            gID += newChar;
        }

        for (int i = 0; i < 3; i++) {

            int newInt = random.nextInt(10);

            gID += newInt;
        }

        return new Group(gID, name);
    }

    // Save personal information and personal tasks.
    private void saveDataToFile(Person person) {

        try {

            String filePath =
                    "./data/users/"
                            + person.getUserID()
                            + ".csv";

            File file = new File(filePath);

            if (!file.exists()) {

                throw new IOException(
                        "User file does not exist."
                );
            }

            StringBuilder data = new StringBuilder();

            data.append(convertPersonToLines(person));

            for (Task task : person.getTasks()) {

                data.append(convertTaskToLine(task));
            }

            try (FileWriter fw = new FileWriter(filePath)) {

                fw.write(data.toString());
            }

        } catch (IOException e) {

            System.out.println(
                    "Issue writing to "
                            + person.getUserID()
                            + "'s file: "
                            + e.getMessage()
            );
        }
    }

    // Public method so GroupScreenController can save changes.
    public boolean saveDataToFile(Group group) {

        if (group == null) {
            return false;
        }

        try {

            String filePath =
                    "./data/groups/"
                            + group.getGroupID()
                            + ".csv";

            File file = new File(filePath);

            if (!file.exists()) {

                throw new IOException(
                        "Group file does not exist."
                );
            }

            StringBuilder data = new StringBuilder();

            data.append(convertGroupToLines(group));

            for (Task task : group.getMilestones()) {

                data.append(convertTaskToLine(task));
            }

            try (FileWriter fw = new FileWriter(filePath)) {

                fw.write(data.toString());
            }

            System.out.println(
                    "Group saved successfully: "
                            + group.getGroupID()
            );

            return true;

        } catch (IOException | RuntimeException e) {

            System.out.println(
                    "Issue writing to "
                            + group.getGroupID()
                            + "'s file: "
                            + e.getMessage()
            );

            return false;
        }
    }

    public String convertPersonToLines(Person person) {

        return person.getUserID() + ","
                + person.getUsername() + ","
                + person.getPassword() + ","
                + person.getName() + "\n";
    }

    // Save all five task attributes, including group ID.
    public String convertTaskToLine(Task task) {

        String groupID = task.getGroupID();

        if (groupID == null) {
            groupID = "";
        }

        return task.getName() + ","
                + task.getDescription() + ","
                + task.getDueDate().format(
                DateTimeFormatter.ofPattern("MM/dd/yyyy")
        ) + ","
                + task.isComplete() + ","
                + groupID + "\n";
    }

    public String convertGroupToLines(Group group) {

        ArrayList<String> memberIDs =
                new ArrayList<String>();

        for (Person member : group.getMembers()) {

            if (member != null) {

                memberIDs.add(member.getUserID());
            }
        }

        String members = String.join(",", memberIDs);

        return group.getGroupID() + ","
                + group.getName() + "\n"
                + members + "\n";
    }

    // Load a personal task.
    private Task createTaskFromLine(String line) {

        return createTaskFromLine(line, "");
    }

    // Load a task while supporting older CSV files.
    private Task createTaskFromLine(
            String line,
            String defaultGroupID
    ) {

        String[] items = line.split(",", -1);

        if (items.length < 4) {

            throw new IllegalArgumentException(
                    "Invalid task data: " + line
            );
        }

        String dateString = items[2];

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        LocalDate date = LocalDate.parse(
                dateString,
                formatter
        );

        String groupID = defaultGroupID;

        if (items.length >= 5
                && !items[4].trim().isEmpty()) {

            groupID = items[4];
        }

        return new Task(
                items[0],
                items[1],
                date,
                Boolean.parseBoolean(items[3]),
                groupID
        );
    }

    private boolean isUsernameTaken(String username) {

        // Existing registration placeholder.
        return false;
    }

    // Getters and setters.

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
