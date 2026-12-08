package edu.utsa.cs3443.thiniceapplication.model;

import java.time.LocalDate;
import java.util.ArrayList;

public class Group {
    private String groupID;
    private String name;
    private ArrayList<Person> members;
    private Person groupLeader;
    private ArrayList<Task> milestones;

    public Group(String groupID, String name){
        this.groupID = groupID;
        this.name = name;
        this.members = new ArrayList<Person>();
        this.groupLeader = null;
        this.milestones = new ArrayList<Task>();
    }

    public Group(String groupID, String name, ArrayList<Person> members, Person groupLeader, ArrayList<Task> milestones){
        this.groupID = groupID;
        this.name = name;
        this.members = members;
        this.groupLeader = groupLeader;
        this.milestones = milestones;
    }

    public void addMember(Person member){
        if(member == null){
            members.add(null);
        }
        else if(!member.isMemberOf(this)){
            members.add(member);
        }

    }

    public void removeMember(Person member){
        if(member.isMemberOf(this)){
            members.remove(member);
        }
    }

    public void addMilestone(Task milestone){
        milestones.add(milestone);
    }

    public void completeMilestone(Task milestone){
        milestone.markComplete();
    }

    public void undoMilestone(Task milestone) { milestone.markIncomplete();}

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

    public double calculateMemberCompletion(Person member){
        return member.calculateCompletion(groupID);
    }

    public void removeMilestone(Task milestone){
        milestones.remove(milestone);
    }

    public String toString(){
        return groupID + ": " + name + ", Leader: " + groupLeader + ", Members: " + members + ", Milestones " + milestones + "\n";
    }

    public ArrayList<Person> getMembers(){
        return this.members;
    }

    public String getGroupID(){
        return this.groupID;
    }

    public Person getGroupLeader(){
        return this.groupLeader;
    }

    public String getName(){
        return this.name;
    }

    public ArrayList<Task> getMilestones(){
        return this.milestones;
    }

    public void setGroupID(String groupID){
        this.groupID = groupID;
    }

    public void setGroupLeader(Person member){
        if(member.isMemberOf(this)){
            this.groupLeader = member;
        }
    }

    public void setName(String name){
        this.name = name;
    }

    public void setMembers(ArrayList<Person> members){
        this.members = members;
    }

    public void setMilestones(ArrayList<Task> milestones){
        this.milestones = milestones;
    }

}
