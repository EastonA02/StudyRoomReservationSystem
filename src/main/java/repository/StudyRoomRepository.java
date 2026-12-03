package repository;

import domain.StudyRoom;

import java.util.List;

public interface StudyRoomRepository {
    // retrieve all rooms so student can select
    List<StudyRoom> getRooms();
    //retrieve specific room when being booked/chosen
    StudyRoom getById(String roomId);
    //store new room
    void save(StudyRoom studyRoom);
}
