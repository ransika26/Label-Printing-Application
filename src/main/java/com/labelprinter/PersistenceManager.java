package com.labelprinter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class PersistenceManager {
    private static final String FILE_PATH = "printed_labels.json";
    private Gson gson = new Gson();

    public void savePrintedStatus(Map<String, Boolean> printedMap) {
        try (Writer writer = new FileWriter(FILE_PATH)) {
            gson.toJson(printedMap, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Map<String, Boolean> loadPrintedStatus() {
        if (!new File(FILE_PATH).exists()) {
            return new HashMap<>();
        }
        try (Reader reader = new FileReader(FILE_PATH)) {
            Type type = new TypeToken<HashMap<String, Boolean>>(){}.getType();
            return gson.fromJson(reader, type);
        } catch (IOException e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }
}