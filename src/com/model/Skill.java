package com.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Skill implements Identifiable {
    private int id;
    private String name;

    public Skill() {
    }

    public Skill(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("skill_id", id);
        map.put("name", name);
        return map;
    }
}
