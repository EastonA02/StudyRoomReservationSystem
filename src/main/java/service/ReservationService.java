package service;

import domain.Reservation;
import domain.ReservationStatus;
import domain.StudyRoom;
import repository.ReservationRepository;
import repository.StudyRoomRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationService {
    private StudyRoomRepository roomRepository;
    private ReservationRepository reservationRepository;

    public ReservationService(StudyRoomRepository roomRepository,
                              ReservationRepository reservationRepository){
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    //check if user requested room is valid/open
    public boolean checkAvailability(String roomId,
                                     LocalDateTime startTime,
                                     LocalDateTime endTime) {

        //find selected room by user
        StudyRoom room = roomRepository.getById(roomId);

        if (room == null || !room.isAvailable()) {
            return false;
        }

        //validate start time is before end time
        if (!startTime.isBefore(endTime)) {
            return false;
        }

        for (Reservation reservation : reservationRepository.getReservations()) {

            //room found + available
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
}
