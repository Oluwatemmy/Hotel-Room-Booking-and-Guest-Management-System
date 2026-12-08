
package hotelmanagement.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DateValidator {

    // Longest stay a single booking may cover
    public static final int MAX_STAY_NIGHTS = 30;

    // Checks booking dates against today's date
    public static void validateBookingDates(
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        validateBookingDates(checkIn, checkOut, LocalDate.now());
    }

    // Throws an IllegalArgumentException naming the exact problem.
    // "today" is a parameter so the rules can be checked for any date
    public static void validateBookingDates(
            LocalDate checkIn,
            LocalDate checkOut,
            LocalDate today
    ) {

        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException(
                    "Please enter both a check-in and a check-out date."
            );
        }

        if (checkIn.isBefore(today)) {
            throw new IllegalArgumentException(
                    "Check-in date cannot be in the past."
            );
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException(
                    "Check-out date must be after the check-in date."
            );
        }

        if (ChronoUnit.DAYS.between(checkIn, checkOut) > MAX_STAY_NIGHTS) {
            throw new IllegalArgumentException(
                    "A booking cannot be longer than " +
                            MAX_STAY_NIGHTS + " nights."
            );
        }
    }

    // Checks whether two booking periods overlap
    public static boolean doDatesOverlap(
            LocalDate start1,
            LocalDate end1,
            LocalDate start2,
            LocalDate end2
    ) {

        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
