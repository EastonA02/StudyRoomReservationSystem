package service;

import domain.Reservation;
import domain.ReservationStatus;
import repository.ReservationRepository;
import java.time.LocalDateTime;

public class OverlapCheck extends ReservationCheck {

    private final ReservationRepository reservationRepository;

    public OverlapCheck(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Override
    protected boolean validate(String roomId, LocalDateTime startTime,
                               LocalDateTime endTime, String reservationId) {

        for (Reservation reservation : reservationRepository.getReservations()) {

            //skip reservation being modified
            if (reservation.getReservationId().equals(reservationId)) {
                continue;
            }

            //check reservations for the same room that aren't cancelled
            if (reservation.getRoomId().equals(roomId) &&
                    reservation.getStatus() != ReservationStatus.CANCELLED) {

                //check for overlapping timess
                if (startTime.isBefore(reservation.getEndTime()) &&
                        endTime.isAfter(reservation.getStartTime())) {
                    return false;
                }
            }
        }

        return true;
    }
}