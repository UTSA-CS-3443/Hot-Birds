package edu.utsa.cs3443.hotbirds.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * One bird sighting recorded by a user: who saw it, the species, how many
 * birds, when (time, AM/PM and date) and where (street address and location
 * name).
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public class Observation {
    private String observer;
    private String species;
    private int count;
    private String time;
    private String amPm;
    private String date;
    private String address;
    private String location;

    /**
     * Creates a new observation with every field filled in.
     *
     * @param observer username of the person who saw the bird
     * @param species  name of the bird species
     * @param count    number of birds seen
     * @param time     time of the sighting, such as "12:00"
     * @param amPm     "AM" or "PM"
     * @param date     date of the sighting in M/d/yyyy format
     * @param address  street address of the sighting
     * @param location short name for the place
     */
    public Observation(String observer, String species, int count, String time, String amPm,
                       String date, String address, String location) {
        this.observer = observer;
        this.species = species;
        this.count = count;
        this.time = time;
        this.amPm = amPm;
        this.date = date;
        this.address = address;
        this.location = location;
    }

    /**
     * Returns the username of the person who recorded this sighting.
     *
     * @return the observer's username
     */
    public String getObserver() { return observer; }

    /**
     * Returns the species of bird that was seen.
     *
     * @return the species name
     */
    public String getSpecies() { return species; }

    /**
     * Returns how many birds were seen.
     *
     * @return the number of birds
     */
    public int getCount() { return count; }

    /**
     * Returns the time of the sighting, without AM or PM.
     *
     * @return the time, such as "12:00"
     */
    public String getTime() { return time; }

    /**
     * Returns whether the sighting was in the morning or afternoon/evening.
     *
     * @return "AM" or "PM"
     */
    public String getAmPm() { return amPm; }

    /**
     * Returns the date of the sighting as it was saved.
     *
     * @return the date in M/d/yyyy format
     */
    public String getDate() { return date; }

    /**
     * Returns the street address where the bird was seen.
     *
     * @return the street address
     */
    public String getAddress() { return address; }

    /**
     * Returns the short name for the place where the bird was seen.
     *
     * @return the location name, such as "Mitchell Lake"
     */
    public String getLocation() { return location; }

    /**
     * Builds the short date and time label shown in the observations list,
     * such as "Sep 2 · 12:00 PM". If the saved date isn't in M/d/yyyy format,
     * the original date text is used instead.
     *
     * @return the formatted date and time label
     */
    public String getDisplayDate() {
        String day = date;
        try {
            day = LocalDate.parse(date, DateTimeFormatter.ofPattern("M/d/yyyy"))
                    .format(DateTimeFormatter.ofPattern("MMM d", Locale.US));
        } catch (DateTimeParseException ignored) { }
        return day + " · " + time + " " + amPm;
    }

    /**
     * Sets the username of the person who recorded this sighting.
     *
     * @param observer the observer's username
     */
    public void setObserver(String observer) { this.observer = observer; }

    /**
     * Sets the species of bird that was seen.
     *
     * @param species the species name
     */
    public void setSpecies(String species) { this.species = species; }

    /**
     * Sets how many birds were seen.
     *
     * @param count the number of birds
     */
    public void setCount(int count) { this.count = count; }

    /**
     * Sets the time of the sighting, without AM or PM.
     *
     * @param time the time, such as "12:00"
     */
    public void setTime(String time) { this.time = time; }

    /**
     * Sets whether the sighting was AM or PM.
     *
     * @param amPm "AM" or "PM"
     */
    public void setAmPm(String amPm) { this.amPm = amPm; }

    /**
     * Sets the date of the sighting.
     *
     * @param date the date in M/d/yyyy format
     */
    public void setDate(String date) { this.date = date; }

    /**
     * Sets the street address where the bird was seen.
     *
     * @param address the street address
     */
    public void setAddress(String address) { this.address = address; }

    /**
     * Sets the short name for the place where the bird was seen.
     *
     * @param location the location name
     */
    public void setLocation(String location) { this.location = location; }
}