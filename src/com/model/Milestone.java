package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Milestone implements Identifiable {
    private int id;
    private int planId;
    private String milestoneText;
    private boolean done;
    private int stepNo;

    public Milestone() {
    }

    public Milestone(int id, int planId, String milestoneText, boolean done, int stepNo) {
        this.id = id;
        this.planId = planId;
        this.milestoneText = milestoneText;
        this.done = done;
        this.stepNo = stepNo;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPlanId() { return planId; }
    public void setPlanId(int planId) { this.planId = planId; }

    public String getMilestoneText() { return milestoneText; }
    public void setMilestoneText(String milestoneText) { this.milestoneText = milestoneText; }

    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }

    public int getStepNo() { return stepNo; }
    public void setStepNo(int stepNo) { this.stepNo = stepNo; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("milestone_id", id);
        map.put("plan_id", planId);
        map.put("milestone_text", milestoneText);
        map.put("is_done", done);
        map.put("step_no", stepNo);
        return map;
    }
}
