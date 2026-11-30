package com.automationexercise.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** What happened in one step of one cell. Written to results/results.json. */
public class StepResult {
    public String id;
    public String name;
    public String status = "pass";   // pass, fail or skipped
    public String error;
    public List<String> notes = new ArrayList<>();
    public String screenshot;
    public Map<String, Object> checks;

    public StepResult() {
        // for Jackson
    }

    public StepResult(String id, String name) {
        this.id = id;
        this.name = name;
    }
}
