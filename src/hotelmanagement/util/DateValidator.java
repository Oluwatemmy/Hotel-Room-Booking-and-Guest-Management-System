
package hotelmanagement.util;

import java.time.LocalDate;

public class DateValidator {

    // Checks whether the booking dates are valid
    public static boolean areDatesValid(
            LocalDate checkIn,
            LocalDate checkOut
    ) {

        if (checkIn == null || checkOut == null) {
            return false;
        }

        // Check-in cannot be in the past
        if (checkIn.isBefore(LocalDate.now())) {
            return false;
        }

        // Check-out must be after check-in
        if (!checkOut.isAfter(checkIn)) {
            return false;
        }

        return true;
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

