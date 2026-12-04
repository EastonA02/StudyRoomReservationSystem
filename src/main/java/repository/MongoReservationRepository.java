package repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import domain.Reservation;
import domain.ReservationStatus;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;

public class MongoReservationRepository implements ReservationRepository {

    private final MongoCollection<Document> collection;

    public MongoReservationRepository(MongoDatabase database) {
        this.collection = database.getCollection("reservations");
    }

    @Override
    public List<Reservation> getReservations() {
        List<Reservation> reservations = new ArrayList<>();

        for (Document doc : collection.find()) {
            reservations.add(toReservation(doc));
        }

        return reservations;
    }

    @Override
    public Reservation getById(String reservationId) {
        Document doc = collection.find(Filters.eq("_id", reservationId)).first();

        if (doc == null) {
            return null;
        }

        return toReservation(doc);
    }

    @Override
    public void save(Reservation reservation) {
        //save new reservation or update existing one
        collection.replaceOne(
                Filters.eq("_id", reservation.getReservationId()),
                toDocument(reservation),
                new ReplaceOptions().upsert(true)
        );
    }

    //convert reservation into a MongoDB document
    private Document toDocument(Reservation reservation) {
        return new Document()
                .append("_id", reservation.getReservationId())
                .append("studentId", reservation.getStudentId())
                .append("roomId", reservation.getRoomId())
                .append("startTime", Date.from(reservation.getStartTime().toInstant(ZoneOffset.UTC)))
                .append("endTime", Date.from(reservation.getEndTime().toInstant(ZoneOffset.UTC)))
                .append("status", reservation.getStatus().name());
    }

    //convert stored dates back to LocalDateTime
    private Reservation toReservation(Document doc) {
        LocalDateTime startTime = LocalDateTime.ofInstant(
                doc.getDate("startTime").toInstant(), ZoneOffset.UTC);

        LocalDateTime endTime = LocalDateTime.ofInstant(
                doc.getDate("endTime").toInstant(), ZoneOffset.UTC);

        return new Reservation(
                doc.getString("_id"),
                doc.getString("studentId"),
                startTime,
                endTime,
                doc.getString("roomId"),
                ReservationStatus.valueOf(doc.getString("status"))
        );
    }
}