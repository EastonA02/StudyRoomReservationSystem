package service;

import domain.StudyRoom;
import repository.StudyRoomRepository;
import java.time.LocalDateTime;

public class RoomAvailabilityCheck extends ReservationCheck {

    private final StudyRoomRepository roomRepository;

    public RoomAvailabilityCheck(StudyRoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    protected boolean validate(String roomId, LocalDateTime startTime,
                               LocalDateTime endTime, String reservationId) {

        StudyRoom room = roomRepository.getById(roomId);

        //check room exists and is available
        if (room == null || !room.isAvailable()) {
            return false;
        }

        return true;
    }
}