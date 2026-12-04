package presentation;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import domain.StudyRoom;
import repository.StudyRoomRepository;
import repository.ReservationRepository;
import repository.MongoStudyRoomRepository;
import repository.MongoReservationRepository;
import service.ReservationService;
import service.ReservationCheck;
import service.RoomAvailabilityCheck;
import service.TimeCheck;
import service.OverlapCheck;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Main {

    public static void main(String[] args) throws IOException {

        //load database configuration
        Properties properties = new Properties();
        FileInputStream file = new FileInputStream("mongodb.properties");
        properties.load(file);
        file.close();

        //connect to database
        MongoClient client = MongoClients.create(properties.getProperty("mongodb.uri"));
        MongoDatabase database = client.getDatabase(properties.getProperty("mongodb.database"));

        StudyRoomRepository roomRepository = new MongoStudyRoomRepository(database);
        ReservationRepository reservationRepository = new MongoReservationRepository(database);

        //add rooms
        if (roomRepository.getRooms().isEmpty()) {
            roomRepository.save(new StudyRoom("R101", true));
            roomRepository.save(new StudyRoom("R102", true));
            roomRepository.save(new StudyRoom("R103", true));
        }

        //set up reservation checks
        ReservationCheck firstCheck = new RoomAvailabilityCheck(roomRepository);
        firstCheck.linkWith(new TimeCheck())
                .linkWith(new OverlapCheck(reservationRepository));

        ReservationService service = new ReservationService(
                roomRepository, reservationRepository, firstCheck);

        ConsoleUI ui = new ConsoleUI(service);
        ui.showMenu();

        client.close();
    }
}