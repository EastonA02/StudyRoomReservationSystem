package service;

import java.time.LocalDateTime;

public abstract class ReservationCheck {

    private ReservationCheck next;

    //connect current handler to the next handler
    public ReservationCheck linkWith(ReservationCheck next) {
        this.next = next;
        return next;
    }

    public boolean check(String roomId, LocalDateTime startTime,
                         LocalDateTime endTime, String reservationId) {

        //stop chain if current validation fails
        if (!validate(roomId, startTime, endTime, reservationId)) {
            return false;
        }

        //continue to next handler if there is one
        return next == null ||
                next.check(roomId, startTime, endTime, reservationId);
    }

    protected abstract boolean validate(String roomId, LocalDateTime startTime,
                                        LocalDateTime endTime, String reservationId);
}