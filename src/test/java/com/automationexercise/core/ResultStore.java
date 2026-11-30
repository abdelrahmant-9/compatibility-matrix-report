package com.automationexercise.core;

import com.automationexercise.model.CellResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Keeps results/results.json up to date.
 * When only some cells are run, the other cells from the last run are kept.
 * The file is saved after every cell, so a crash later does not lose earlier cells.
 */
public class ResultStore {

    private static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private final File file;
    private final List<CellResult> cells = new ArrayList<>();

    public ResultStore(String path, List<String> cellsBeingRun) {
        this.file = new File(path);
        if (file.exists()) {
            try {
                CellResult[] previous = JSON.treeToValue(JSON.readTree(file).get("cells"), CellResult[].class);
                for (CellResult r : previous) {
                    if (!cellsBeingRun.contains(r.id)) cells.add(r);
                }
            } catch (IOException e) {
                System.out.println("Could not read old " + path + ", starting fresh: " + e.getMessage());
            }
        }
    }

    public synchronized void save(CellResult result) {
        cells.removeIf(c -> c.id.equals(result.id));
        cells.add(result);
        cells.sort(Comparator.comparing(c -> c.id));
        ObjectNode root = JSON.createObjectNode();
        root.put("runAt", Instant.now().toString());
        root.set("cells", JSON.valueToTree(cells));
        try {
            file.getParentFile().mkdirs();
            JSON.writeValue(file, root);
        } catch (IOException e) {
            throw new RuntimeException("Could not write " + file, e);
        }
    }
}
