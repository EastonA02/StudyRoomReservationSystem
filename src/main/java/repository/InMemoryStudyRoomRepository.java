package repository;

import domain.StudyRoom;

import java.util.ArrayList;
import java.util.List;

public class InMemoryStudyRoomRepository implements StudyRoomRepository{

    //In memory array of roms
    private List<StudyRoom> rooms = new ArrayList<>();

    @Override
    public List<StudyRoom> getRooms() {
        return new ArrayList<>(rooms);
    }

    @Override
    public StudyRoom getById(String roomId) {
        for (StudyRoom room : rooms) {
            if (room.getRoomId().equals(roomId)) {
                return room;
            }
        }
        return null;
    }

    @Override
    public void save(StudyRoom studyRoom) {
        // Check if room already exists
        StudyRoom existingRoom = getById(studyRoom.getRoomId());

        if (existingRoom != null) {
            rooms.remove(existingRoom);
        }

        rooms.add(studyRoom);
    }
}
