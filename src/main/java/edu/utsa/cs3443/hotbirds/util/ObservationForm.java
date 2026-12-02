package edu.utsa.cs3443.hotbirds.util;

import edu.utsa.cs3443.hotbirds.model.Observation;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Shared form helpers for the Add and Edit screens, so both read and write the
 * observation fields the same way. It turns what a user types into a model
 * Observation, so it is a helper rather than a screen or stored data.
 *
 * @author Jacob Martinez
 * @author Zaid Haq
 * @author Makaila Poolas
 * @author Daniel Morman
 */
public final class ObservationForm {
    /** The date format used in the CSV file, e.g. "9/2/2026". */
    public static final DateTimeFormatter CSV_DATE = DateTimeFormatter.ofPattern("M/d/yyyy");

    /** Prevents creating instances of this utility class. */
    private ObservationForm() { }

    /**
     * Builds an Observation from what's typed on a form.
     * Returns {@code null} if a field is empty, the quantity isn't a positive number,
     * or the time is unreadable.
     *
     * @param observer     the username of the person recording it; "guest" if blank
     * @param species      the bird species selected
     * @param quantityText the number of birds seen, as typed
     * @param date         the date of the sighting
     * @param timeText     the time of the sighting, e.g. "6:40 AM"
     * @param location     where the birds were seen
     * @return the new Observation, or {@code null} if the input is invalid
     */
    public static Observation build(String observer, String species, String quantityText,
                             LocalDate date, String timeText, String location) {
        if (species == null || date == null || quantityText == null || timeText == null
                || location == null || quantityText.isBlank() || timeText.isBlank()
                || location.isBlank()) {
            return null;
        }

        int count;
        try {
            count = Integer.parseInt(quantityText.trim());
        } catch (NumberFormatException e) {
            return null;
        }
        if (count < 1) {
            return null;
        }

        // "6:40 AM" splits into the time and the AM/PM halves the CSV keeps separately
        String[] timeParts = timeText.trim().split("\\s+");
        if (timeParts.length != 2) {
            return null;
        }
        String time = timeParts[0];
        String amPm = timeParts[1].toUpperCase();
        if (!amPm.equals("AM") && !amPm.equals("PM")) {
            return null;
        }

        String user = (observer == null || observer.isBlank()) ? "guest" : observer.trim();
        String place = location.trim();
        // The form has one location box, so the address and the short name start out the same
        return new Observation(user, species, count, time, amPm, date.format(CSV_DATE), place, place);
    }

    /**
     * Reads a CSV date ("9/2/2026") back into something the DatePicker can show.
     *
     * @param date the date as saved in the CSV file
     * @return the parsed date, or {@code null} if it can't be read
     */
    public static LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date, CSV_DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
