package repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import domain.StudyRoom;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class MongoStudyRoomRepository implements StudyRoomRepository {

    private final MongoCollection<Document> collection;

    public MongoStudyRoomRepository(MongoDatabase database) {
        this.collection = database.getCollection("rooms");
    }

    @Override
    public List<StudyRoom> getRooms() {
        List<StudyRoom> rooms = new ArrayList<>();

        for (Document doc : collection.find()) {
            rooms.add(toStudyRoom(doc));
        }

        return rooms;
    }

    @Override
    public StudyRoom getById(String roomId) {
        Document doc = collection.find(Filters.eq("_id", roomId)).first();

        if (doc == null) {
            return null;
        }

        return toStudyRoom(doc);
    }

    @Override
    public void save(StudyRoom room) {
        //insert room if new, otherwise update existing room
        collection.replaceOne(
                Filters.eq("_id", room.getRoomId()),
                toDocument(room),
                new ReplaceOptions().upsert(true)
        );
    }

    //convert room object to document
    private Document toDocument(StudyRoom room) {
        return new Document()
                .append("_id", room.getRoomId())
                .append("isAvailable", room.isAvailable());
    }

    //convert document back to room object
    private StudyRoom toStudyRoom(Document doc) {
        return new StudyRoom(
                doc.getString("_id"),
                doc.getBoolean("isAvailable")
        );
    }
}