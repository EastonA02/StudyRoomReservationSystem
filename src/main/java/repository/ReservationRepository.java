package repository;

import domain.Reservation;

import java.util.List;

public interface ReservationRepository {
    //retrieve all reservations when looking to create new one
    List<Reservation> getReservations();
    //retrieve specific reservation to modify, cancel or check in
    Reservation getById(String reservationId);
    //create and store new reservation
    void save(Reservation reservation);

}
