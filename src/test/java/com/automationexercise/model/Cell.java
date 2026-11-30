package com.automationexercise.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * One cell of the matrix: one browser engine + one screen size + one mode.
 * Filled from data/matrix.json.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Cell {
    public String id;
    public String engine;     // chromium, webkit or firefox
    public String platform;   // mobile, tablet or desktop
    public int width;
    public int height;
    public double dpr;        // device pixel ratio
    public String mode;       // normal, zoom200 or text200
    public String weightKey;  // e.g. mobile-chromium, links to trafficWeights
    public String label;

    @JsonIgnore
    public boolean isTouch() {
        return !platform.equals("desktop");
    }

    @JsonIgnore
    public boolean isZoom200() {
        return "zoom200".equals(mode);
    }

    @JsonIgnore
    public boolean isText200() {
        return "text200".equals(mode);
    }

    @Override
    public String toString() {
        // TestNG prints this in the report, so make it readable
        return id + " " + label;
    }
}
