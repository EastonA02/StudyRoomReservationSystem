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
    //Repository injection
    private final StudyRoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    //Chain of responsibility injection
    private final ReservationCheck firstCheck;
    public ReservationService(StudyRoomRepository roomRepository,
                              ReservationRepository reservationRepository, ReservationCheck firstCheck){
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
        this.firstCheck = firstCheck;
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

        //chain of responsibility implementation
        return firstCheck.check(roomId, startTime, endTime, reservationId);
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
    public Reservation modifyReservation(String reservationId, String roomId,
                                         LocalDateTime startTime, LocalDateTime endTime) {

        //check reservation exists
        Reservation reservation = reservationRepository.getById(reservationId);

        if (reservation == null) {
            return null;
        }

        //check availability
        if (!checkAvailability(roomId, startTime, endTime, reservationId)) {
            return null;
        }

        //attempt to modify reservation
        if (!reservation.modify(roomId, startTime, endTime)) {
            return null;
        }

        //save updated reservation
        reservationRepository.save(reservation);

        return reservation;
    }

    //Feature 3: cancel reservation
    public Reservation cancelReservation(String reservationId) {

        //check reservation exists
        Reservation reservation = reservationRepository.getById(reservationId);

        if (reservation == null) {
            return null;
        }

        //attempt to cancel reservation, if unsuccessful return null
        if (!reservation.cancel()) {
            return null;
        }

        //save updated reservation
        reservationRepository.save(reservation);

        return reservation;
    }

    //Feature 4: check in
    public Reservation checkIn(String reservationId) {

        //check reservation exists
        Reservation reservation = reservationRepository.getById(reservationId);

        if (reservation == null) {
            return null;
        }

        //attempt to check in
        if (!reservation.checkIn()) {
            return null;
        }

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
