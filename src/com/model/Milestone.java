package com.model;

public class Milestone {
    private int milestoneId;
    private int planId;
    private String milestoneText;
    private boolean isDone;
    private int stepNo;

    public Milestone() {
    }

    public Milestone(int milestoneId, int planId, String milestoneText, boolean isDone, int stepNo) {
        this.milestoneId = milestoneId;
        this.planId = planId;
        this.milestoneText = milestoneText;
        this.isDone = isDone;
        this.stepNo = stepNo;
    }

    public int getMilestoneId() {
        return milestoneId;
    }

    public void setMilestoneId(int milestoneId) {
        this.milestoneId = milestoneId;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public String getMilestoneText() {
        return milestoneText;
    }

    public void setMilestoneText(String milestoneText) {
        this.milestoneText = milestoneText;
    }

    public boolean isDone() {
        return isDone;
    }

    public void setDone(boolean done) {
        isDone = done;
    }

    public int getStepNo() {
        return stepNo;
    }

    public void setStepNo(int stepNo) {
        this.stepNo = stepNo;
    }

    public String toString() {
        return "{milestoneId = " + milestoneId + ", planId = " + planId
                + ", stepNo = " + stepNo + ", isDone = " + isDone
                + ", milestoneText = " + milestoneText + "}";
    }
}