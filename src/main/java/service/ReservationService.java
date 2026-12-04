package service;

import domain.Reservation;
import domain.ReservationStatus;
import domain.StudyRoom;
import repository.ReservationRepository;
import repository.StudyRoomRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReservationService {
    private final StudyRoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public ReservationService(StudyRoomRepository roomRepository,
                              ReservationRepository reservationRepository){
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    //check availability when creating a reservation
    public boolean checkAvailability(String roomId,
                                     LocalDateTime startTime,
                                     LocalDateTime endTime) {

        return checkAvailability(roomId, startTime, endTime, null);
    }

    //check if user requested room is valid/open
    public boolean checkAvailability(String roomId,
                                     LocalDateTime startTime,
                                     LocalDateTime endTime,
                                     String reservationId) {

        //find selected room by user
        StudyRoom room = roomRepository.getById(roomId);

        /*return false when room unavailable,
        not allowing creation/modification
        */
        if (room == null || !room.isAvailable()) {
            return false;
        }

        //validate start time is before end time
        if (!startTime.isBefore(endTime)) {
            return false;
        }

        for (Reservation reservation : reservationRepository.getReservations()) {

            //skip reservation being modified
            if (reservation.getReservationId().equals(reservationId)) {
                continue;
            }

            //room found + available
            /*
            skip over cancelled reservations, which allows new or modified
            reservations to use its time slot
            */
            if (reservation.getRoomId().equals(roomId)
                    && reservation.getStatus() != ReservationStatus.CANCELLED) {

                if (startTime.isBefore(reservation.getEndTime())
                        && endTime.isAfter(reservation.getStartTime())) {
                    return false;
                }
            }
        }

        return true;
    }

    //finds all rooms available for a given time period.
    public List<StudyRoom> findAvailableRooms(LocalDateTime startTime,
                                              LocalDateTime endTime) {

        List<StudyRoom> availableRooms = new ArrayList<>();

        for (StudyRoom room : roomRepository.getRooms()) {

            if (checkAvailability(room.getRoomId(), startTime, endTime)) {
                availableRooms.add(room);
            }
        }

        return availableRooms;
    }

    //Feature 1: create reservation
    public Reservation createReservation(String studentId,
                                         String roomId,
                                         LocalDateTime startTime,
                                         LocalDateTime endTime){

        //check room and given time is available
        if(!checkAvailability(roomId, startTime, endTime)){
            return null;
        }

        //create reservation object
        Reservation reservation = new Reservation(
                UUID.randomUUID().toString(),
                studentId,
                startTime,
                endTime,
                roomId,
                ReservationStatus.CONFIRMED
        );

        //save reservation
        reservationRepository.save(reservation);

        return reservation;
    }

    //Feature 2: modify reservation
    public Reservation modifyReservation(String reservationId,
                                         String roomId,
                                         LocalDateTime startTime,
                                         LocalDateTime endTime){
        //check reservation exists
        Reservation reservation = reservationRepository.getById(reservationId);

        //ensure reservation exists and is confirmed
        if (reservation == null ||
                reservation.getStatus() != ReservationStatus.CONFIRMED) {
            return null;
        }

        //check availability
        if (!checkAvailability(roomId, startTime, endTime, reservationId)) {
            return null;
        }

        //modify reservation
        reservation.modify(roomId, startTime, endTime);

        //save updated reservation
        reservationRepository.save(reservation);

        return reservation;
    }

    //Feature 3: cancel reservation:
    public Reservation cancelReservation(String reservationId){

        //check reservation exists
        Reservation reservation = reservationRepository.getById(reservationId);

        //ensure reservation exists and is confirmed
        if (reservation == null ||
                reservation.getStatus() != ReservationStatus.CONFIRMED) {
            return null;
        }

        //cancel reservation
        reservation.cancel();

        //save updated reservation
        reservationRepository.save(reservation);

        return reservation;
    }

    //Feature 4: check in
    public Reservation checkIn(String reservationId){

        //check reservation exists
        Reservation reservation = reservationRepository.getById(reservationId);

        //ensure reservation exists and is confirmed
        if (reservation == null ||
                reservation.getStatus() != ReservationStatus.CONFIRMED) {
            return null;
        }

        //check in reservation
        reservation.checkIn();

        //save updated reservation
        reservationRepository.save(reservation);

        return reservation;
    }

    //Feature 5: mark room unavailable
    public StudyRoom markRoomUnavailable(String roomId){

        //check room exists
        StudyRoom room = roomRepository.getById(roomId);

        if (room == null) {
            return null;
        }

        //mark room unavailable
        room.setAvailable(false);

        //save updated room
        roomRepository.save(room);

        return room;
    }

    //Supporting methods for the console:

    //find all reservations belonging to a student
    //ie: when you want to modify your existing reservation
    public List<Reservation> getStudentReservations(String studentId){

        List<Reservation> studentReservations = new ArrayList<>();

        for (Reservation reservation : reservationRepository.getReservations()) {

            if (reservation.getStudentId().equals(studentId)) {
                studentReservations.add(reservation);
            }
        }

        return studentReservations;
    }

    //retrieve all study rooms
    //ie: staff wanting to update room availability status
    public List<StudyRoom> getRooms(){

        return roomRepository.getRooms();
    }
}
