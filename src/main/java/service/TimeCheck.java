package service;

import java.time.LocalDateTime;

public class TimeCheck extends ReservationCheck {

    @Override
    protected boolean validate(String roomId, LocalDateTime startTime,
                               LocalDateTime endTime, String reservationId) {

        //start time must be before end time
        if (!startTime.isBefore(endTime)) {
            return false;
        }

        return true;
    }
}