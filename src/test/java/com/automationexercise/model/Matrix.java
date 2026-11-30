package com.automationexercise.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/** data/matrix.json as a Java object. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Matrix {
    public String site;
    public Map<String, Object> trafficWeights;
    public List<Cell> cells;

    public static Matrix load(String path) {
        try {
            return new ObjectMapper().readValue(new File(path), Matrix.class);
        } catch (IOException e) {
            throw new RuntimeException("Could not read " + path, e);
        }
    }
}
