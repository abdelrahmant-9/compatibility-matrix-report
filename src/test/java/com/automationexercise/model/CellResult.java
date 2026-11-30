package com.automationexercise.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

/** The cell settings plus the result of every step. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CellResult {
    public String id;
    public String engine;
    public String platform;
    public int width;
    public int height;
    public double dpr;
    public String mode;
    public String weightKey;
    public String label;
    public boolean blocked;
    public String blockedReason;
    public List<StepResult> steps = new ArrayList<>();

    public CellResult() {
        // for Jackson
    }

    public CellResult(Cell cell) {
        id = cell.id;
        engine = cell.engine;
        platform = cell.platform;
        width = cell.width;
        height = cell.height;
        dpr = cell.dpr;
        mode = cell.mode;
        weightKey = cell.weightKey;
        label = cell.label;
    }
}
