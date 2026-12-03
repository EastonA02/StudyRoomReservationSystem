package repository;

import domain.Reservation;

import java.util.ArrayList;
import java.util.List;

public class InMemoryReservationRepository implements ReservationRepository{
    private List<Reservation> reservations = new ArrayList<>();

    @Override
    public List<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }

    @Override
    public Reservation getById(String reservationId) {
        for (Reservation reservation : reservations) {
            if (reservation.getReservationId().equals(reservationId)) {
                return reservation;
            }
        }
        return null;
    }

    @Override
    public void save(Reservation reservation) {
        Reservation existingReservation = getById(reservation.getReservationId());

        if (existingReservation != null) {
            reservations.remove(existingReservation);
        }

        reservations.add(reservation);
    }
}
