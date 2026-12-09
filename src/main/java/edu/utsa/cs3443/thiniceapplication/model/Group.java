/**
 * Represents a group in the Thin Ice application.
 * Each group has members, a group leader, and milestones
 * that can be tracked for completion.
 *
 * @authors Lyssa, Becca
 */
package edu.utsa.cs3443.thiniceapplication.model;

import java.time.LocalDate;
import java.util.ArrayList;

public class Group {
    private String groupID;
    private String name;
    private ArrayList<Person> members;
    private Person groupLeader;
    private ArrayList<Task> milestones;

    /**
     * Creates a group with an ID and name.
     * Initializes empty member and milestone lists.
     *
     * @param groupID the ID assigned to the group
     * @param name the name of the group
     */
    public Group(String groupID, String name){
        this.groupID = groupID;
        this.name = name;
        this.members = new ArrayList<Person>();
        this.groupLeader = null;
        this.milestones = new ArrayList<Task>();
    }

    /**
     * Creates a group with its existing members, leader, and milestones.
     *
     * @param groupID the ID assigned to the group
     * @param name the name of the group
     * @param members the list of group members
     * @param groupLeader the person leading the group
     * @param milestones the list of group milestones
     */
    public Group(String groupID, String name, ArrayList<Person> members, Person groupLeader, ArrayList<Task> milestones){
        this.groupID = groupID;
        this.name = name;
        this.members = members;
        this.groupLeader = groupLeader;
        this.milestones = milestones;
    }

    /**
     * Adds a person to the group if they are not already a member.
     *
     * @param member the person being added
     */
    public void addMember(Person member){
        if(member == null){
            members.add(null);
        }
        else if(!member.isMemberOf(this)){
            members.add(member);
        }

    }

    /**
     * Removes a person from the group if they are currently a member.
     *
     * @param member the person being removed
     */
    public void removeMember(Person member){
        if(member.isMemberOf(this)){
            members.remove(member);
        }
    }

    /**
     * Adds a new milestone to the group's milestone list.
     *
     * @param milestone the milestone being added
     */
    public void addMilestone(Task milestone){
        milestones.add(milestone);
    }

    /**
     * Marks a milestone as completed.
     *
     * @param milestone the milestone being completed
     */
    public void completeMilestone(Task milestone){
        milestone.markComplete();
    }

    /**
     * Changes a completed milestone back to incomplete.
     *
     * @param milestone the milestone being updated
     */
    public void undoMilestone(Task milestone) { milestone.markIncomplete();}

    /**
     * Finds the next milestone based on its due date.
     *
     * @return the next milestone, or null if there are no milestones
     */
    public Task getNextMilestone(){
        if(milestones.isEmpty() || milestones == null){
            return null;
        }
        //search for closest, next due task
        Task mostRecentTask = milestones.get(0);
        for(Task task : milestones){
            if(!task.isComplete()) mostRecentTask = task;
            if(task.getDueDate().isBefore(mostRecentTask.getDueDate())){
                mostRecentTask = task;
            }
        }
        //if the next upcoming task is complete, that means there are no incomplete tasks
        // and it should instead be null
        if(mostRecentTask.isComplete()) { mostRecentTask = null; }
        return mostRecentTask;
    }

    /**
     * Calculates how much of the group's milestones have been completed.
     *
     * @return the completion percentage as a decimal
     */
    public double calculateCompletion(){
        int totalMilestones = milestones.size();
        //System.out.println(milestones.size());
        if(milestones.size() == 0){
            return 0;
        }
        double totalComplete = 0;
        for(Task milestone : milestones){
            //System.out.println(milestone);
            if(milestone.isComplete()){
                totalComplete++;
            }
        }
        return (double) totalComplete/totalMilestones;
    }

    /**
     * Calculates the average completion progress of all group members.
     *
     * @return the average completion percentage of the members
     */
    public double calculateCompletionFromMembers(){
        int totalMembers = members.size();

        double aggregateCompletion = 0;

        for(Person member : members){
            //skip any non-existent members
            if(member == null){
                continue;
            }
            aggregateCompletion += member.calculateCompletion(groupID);
        }

        return aggregateCompletion/totalMembers;
    }

    /**
     * Gets the completion progress of a specific group member.
     *
     * @param member the member whose progress is being checked
     * @return the member's completion percentage
     */
    public double calculateMemberCompletion(Person member){
        return member.calculateCompletion(groupID);
    }

    /**
     * Removes a milestone from the group's milestone list.
     *
     * @param milestone the milestone being removed
     */
    public void removeMilestone(Task milestone){
        milestones.remove(milestone);
    }

    /**
     * Creates a string containing the group's information.
     *
     * @return the group ID, name, leader, members, and milestones
     */
    public String toString(){
        return groupID + ": " + name + ", Leader: " + groupLeader + ", Members: " + members + ", Milestones " + milestones + "\n";
    }

    /**
     * Gets the list of group members.
     *
     * @return the list of members
     */
    public ArrayList<Person> getMembers(){
        return this.members;
    }

    /**
     * Gets the group's ID.
     *
     * @return the group ID
     */
    public String getGroupID(){
        return this.groupID;
    }

    /**
     * Gets the current group leader.
     *
     * @return the group leader
     */
    public Person getGroupLeader(){
        return this.groupLeader;
    }

    /**
     * Gets the group's name.
     *
     * @return the group name
     */
    public String getName(){
        return this.name;
    }

    /**
     * Gets the list of group milestones.
     *
     * @return the milestone list
     */
    public ArrayList<Task> getMilestones(){
        return this.milestones;
    }

    /**
     * Updates the group's ID.
     *
     * @param groupID the new group ID
     */
    public void setGroupID(String groupID){
        this.groupID = groupID;
    }

    /**
     * Sets the group leader if the person belongs to the group.
     *
     * @param member the person being assigned as group leader
     */
    public void setGroupLeader(Person member){
        if(member.isMemberOf(this)){
            this.groupLeader = member;
        }
    }

    /**
     * Updates the group's name.
     *
     * @param name the new group name
     */
    public void setName(String name){
        this.name = name;
    }

    /**
     * Replaces the current list of group members.
     *
     * @param members the new list of members
     */
    public void setMembers(ArrayList<Person> members){
        this.members = members;
    }

    /**
     * Replaces the current list of group milestones.
     *
     * @param milestones the new list of milestones
     */
    public void setMilestones(ArrayList<Task> milestones){
        this.milestones = milestones;
    }

}
