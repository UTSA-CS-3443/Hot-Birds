package edu.utsa.cs3443.hotbirds.model;

import edu.utsa.cs3443.hotbirds.util.CsvUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Loads, queries, and persists bird observations stored in a CSV file.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class ObservationManager {
    private static final String HEADER = "User,Species,Quantity,Time,AM or PM,Date,Location,Location Nickname";

    // One shared manager for the whole app, so every screen sees the same data
    private static ObservationManager shared;

    private final ArrayList<Observation> observationArrayList = new ArrayList<>();
    private final Path filePath;

    /** Creates a manager that uses the default {@code data/observations.csv} file. */
    public ObservationManager() {
        this("data/observations.csv");
    }

    /**
     * Creates a manager that uses the specified CSV file.
     *
     * @param filePath path to the observations CSV
     */
    public ObservationManager(String filePath) {
        this.filePath = Path.of(filePath);
    }

    /**
     * The one manager the screens share. Loads the CSV the first time it is called,
     * so every screen reads the same list instead of its own copy.
     */
    public static ObservationManager shared() {
        if (shared == null) {
            shared = new ObservationManager();
            try {
                shared.loadObservations();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return shared;
    }

    /**
     * Adds an observation to the in-memory list without writing it to disk.
     *
     * @param observation observation to add
     */
    public void addObservation(Observation observation) {
        observationArrayList.add(observation);
    }

    /**
     * Replaces the in-memory observations with records read from the CSV.
     *
     * @throws IOException if the file exists but cannot be read
     */
    public void loadObservations() throws IOException {
        observationArrayList.clear();
        if (!Files.exists(filePath)) {
            return; // nothing saved yet
        }
        try (BufferedReader br = Files.newBufferedReader(filePath)) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                Observation o = convertLineToObservation(line);
                if (o != null) {
                    observationArrayList.add(o);
                }
            }
        }
    }

    /**
     * Finds the first observation whose species exactly matches the argument.
     *
     * @param species species name to find
     * @return first matching observation, or {@code null} if none exists
     */
    public Observation findObservation(String species) {
        for (Observation o : observationArrayList) {
            if (o.getSpecies().equals(species)) {
                return o;
            }
        }
        return null;
    }

    /** @return whether an observation exists for the exact species name */
    public boolean doesObservationExist(String species) {
        return findObservation(species) != null;
    }

    /**
     * Persists changes to an observation already held by this manager.
     *
     * @param observation observation to save
     * @return {@code true} if the manager contains the observation
     * @throws IOException if the CSV cannot be written
     */
    public boolean updateObservation(Observation observation) throws IOException {
        if (!observationArrayList.contains(observation)) {
            return false;
        }
        saveDataToFile();
        return true;
    }

    /**
     * Removes the specified observation and persists the new list. If writing
     * fails, restores the observation at its original position.
     *
     * @param observation observation to remove
     * @return {@code true} if the observation was found and removed
     * @throws IOException if the CSV cannot be written
     */
    public boolean deleteObservation(Observation observation) throws IOException {
        int index = observationArrayList.indexOf(observation);
        if (index < 0) {
            return false;
        }
        observationArrayList.remove(index);
        try {
            saveDataToFile();
            return true;
        } catch (IOException e) {
            observationArrayList.add(index, observation); // undo if the file write failed
            throw e;
        }
    }

    /**
     * Writes the CSV header and all in-memory observations to disk.
     *
     * @throws IOException if the destination cannot be created or written
     */
    public void saveDataToFile() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter bw = Files.newBufferedWriter(filePath)) {
            bw.write(HEADER);
            bw.newLine();
            for (Observation o : observationArrayList) {
                bw.write(convertObservationToLine(o));
                bw.newLine();
            }
        }
    }

    /**
     * Parses one CSV row in header order into an observation.
     *
     * @param line CSV row to parse
     * @return parsed observation, or {@code null} if the row is malformed
     */
    public Observation convertLineToObservation(String line) {
        List<String> fields = CsvUtil.split(line);
        if (fields.size() != 8) {
            return null; // malformed row
        }
        try {
            String observer = fields.get(0);
            String species = fields.get(1);
            int count = Integer.parseInt(fields.get(2));
            String time = fields.get(3);
            String amPm = fields.get(4);
            String date = fields.get(5);
            String address = fields.get(6);
            String nickname = fields.get(7);
            return new Observation(observer, species, count, time, amPm, date, address, nickname);
        } catch (NumberFormatException e) {
            return null; // the quantity column wasn't a number
        }
    }

    /**
     * Serializes an observation into the CSV column order used by this manager.
     *
     * @param o observation to serialize
     * @return CSV-formatted row
     */
    public String convertObservationToLine(Observation o) {
        return String.join(",",
                CsvUtil.quote(o.getObserver()), CsvUtil.quote(o.getSpecies()), String.valueOf(o.getCount()),
                CsvUtil.quote(o.getTime()), CsvUtil.quote(o.getAmPm()), CsvUtil.quote(o.getDate()),
                CsvUtil.quote(o.getAddress()), CsvUtil.quote(o.getLocation()));
    }

    /**
     * Adds an observation and immediately persists the updated list. If saving
     * fails, removes the new observation from memory before propagating the error.
     *
     * @param observation observation to add
     * @return {@code true} when the observation was saved
     * @throws IOException if the CSV cannot be written
     */
    public boolean saveNewObservation(Observation observation) throws IOException {
        observationArrayList.add(observation);
        try {
            saveDataToFile();
            return true;
        } catch (IOException e) {
            observationArrayList.remove(observation); // undo if the file write failed
            throw e;
        }
    }

    /**
     * Returns observations logged by the specified username, ignoring case.
     *
     * @param username username whose observations are requested
     * @return a new list of that user's observations; empty for {@code null}
     */
    public ArrayList<Observation> getObservationsFor(String username) {
        ArrayList<Observation> mine = new ArrayList<>();
        if (username == null) {
            return mine;
        }
        for (Observation o : observationArrayList) {
            if (o.getObserver().equalsIgnoreCase(username.trim())) {
                mine.add(o);
            }
        }
        return mine;
    }

    /** @return number of observations logged by the specified username */
    public int getRecordCountFor(String username) {
        return getObservationsFor(username).size();
    }

    /** @return number of observation records across all users */
    public int getTotalRecordCount() {
        return observationArrayList.size();
    }

    /** @return total birds counted across all observation records */
    public int getTotalBirdsCounted() {
        int total = 0;
        for (Observation o : observationArrayList) {
            total += o.getCount();
        }
        return total;
    }

    /**
     * Sums observation quantities by species and orders species by descending
     * total. The returned map preserves that ordering.
     *
     * @return species names mapped to their total quantities, greatest first
     */
    public LinkedHashMap<String, Integer> getBirdsBySpecies() {

        // Step 1: add up the quantities, one running total per species.
        // The key is the species name, the value is the birds counted so far.
        HashMap<String, Integer> totals = new HashMap<>();
        for (Observation o : observationArrayList) {
            String species = o.getSpecies();
            int soFar = totals.getOrDefault(species, 0); // 0 the first time we see it
            totals.put(species, soFar + o.getCount());
        }

        // Step 2: pull the names out one at a time, biggest total first,
        // and add each to the result. A LinkedHashMap keeps that order.
        LinkedHashMap<String, Integer> sorted = new LinkedHashMap<>();
        List<String> remaining = new ArrayList<>(totals.keySet());
        while (!remaining.isEmpty()) {
            String biggest = remaining.get(0);
            for (String name : remaining) {
                if (totals.get(name) > totals.get(biggest)) {
                    biggest = name;
                }
            }
            sorted.put(biggest, totals.get(biggest));
            remaining.remove(biggest);
        }
        return sorted;
    }

    /** @return number of observation records for the exact species name */
    public int getSightingCountFor(String species) {
        int count = 0;
        for (Observation o : observationArrayList) {
            if (o.getSpecies().equals(species)) {
                count++;
            }
        }
        return count;
    }

    /** @return the manager's mutable in-memory observation list */
    public ArrayList<Observation> getObservationArrayList() {
        return observationArrayList;
    }


}