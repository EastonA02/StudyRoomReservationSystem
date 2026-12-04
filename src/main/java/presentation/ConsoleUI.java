package presentation;

import service.ReservationService;
import domain.Reservation;
import domain.StudyRoom;

import java.util.Scanner;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.DateTimeException;

public class ConsoleUI {

    private final ReservationService service;
    private final Scanner scanner;

    public ConsoleUI(ReservationService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void showMenu() {

        while (true) {
            System.out.println("\n--------------------------------");
            System.out.println("Study Room Reservation System");
            System.out.println("--------------------------------");
            System.out.println("1. Student");
            System.out.println("2. Library Staff");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                studentMenu();
            } else if (choice.equals("2")) {
                staffMenu();
            } else if (choice.equals("3")) {
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }

    private void studentMenu() {

        System.out.print("Enter student ID: ");
        String studentId = scanner.nextLine();

        while (true) {
            System.out.println("\n--------------------------------");
            System.out.println("Student Menu");
            System.out.println("--------------------------------");
            System.out.println("1. Create reservation");
            System.out.println("2. Modify reservation");
            System.out.println("3. Cancel reservation");
            System.out.println("4. Check in");
            System.out.println("5. View my reservations");
            System.out.println("6. Back");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            try {

                //create reservation
                if (choice.equals("1")) {

                    System.out.print("Enter start hour (0-23): ");
                    int startHour = Integer.parseInt(scanner.nextLine());

                    System.out.print("Enter end hour (0-23): ");
                    int endHour = Integer.parseInt(scanner.nextLine());

                    LocalDateTime startTime = LocalDate.now().atTime(startHour, 0);
                    LocalDateTime endTime = LocalDate.now().atTime(endHour, 0);

                    List<StudyRoom> rooms = service.findAvailableRooms(startTime, endTime);

                    if (rooms.isEmpty()) {
                        System.out.println("No rooms available.");
                        continue;
                    }

                    System.out.println("Available rooms:");

                    for (StudyRoom room : rooms) {
                        System.out.println(room.getRoomId());
                    }

                    System.out.print("Enter room ID: ");
                    String roomId = scanner.nextLine();

                    Reservation reservation = service.createReservation(
                            studentId, roomId, startTime, endTime);

                    if (reservation == null) {
                        System.out.println("Unable to create reservation.");
                    } else {
                        System.out.println("Reservation confirmed.");
                        System.out.println("Reservation ID: " + reservation.getReservationId());
                    }

                } else if (choice.equals("2") || choice.equals("3") || choice.equals("4")) {

                    //display reservations belonging to student
                    List<Reservation> reservations = service.getStudentReservations(studentId);

                    if (reservations.isEmpty()) {
                        System.out.println("No reservations found.");
                        continue;
                    }

                    for (Reservation reservation : reservations) {
                        System.out.println("--------------------------------");
                        System.out.println("ID: " + reservation.getReservationId());
                        System.out.println("Room: " + reservation.getRoomId());
                        System.out.println("Start: " + reservation.getStartTime());
                        System.out.println("End: " + reservation.getEndTime());
                        System.out.println("Status: " + reservation.getStatus());
                    }

                    System.out.print("Enter reservation ID: ");
                    String reservationId = scanner.nextLine();

                    //make sure reservation belongs to student
                    boolean found = false;

                    for (Reservation reservation : reservations) {
                        if (reservation.getReservationId().equals(reservationId)) {
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println("Reservation not found.");
                        continue;
                    }

                    //modify reservation
                    if (choice.equals("2")) {

                        System.out.print("Enter new room ID: ");
                        String roomId = scanner.nextLine();

                        System.out.print("Enter new start hour (0-23): ");
                        int startHour = Integer.parseInt(scanner.nextLine());

                        System.out.print("Enter new end hour (0-23): ");
                        int endHour = Integer.parseInt(scanner.nextLine());

                        LocalDateTime startTime = LocalDate.now().atTime(startHour, 0);
                        LocalDateTime endTime = LocalDate.now().atTime(endHour, 0);

                        Reservation reservation = service.modifyReservation(
                                reservationId, roomId, startTime, endTime);

                        if (reservation == null) {
                            System.out.println("Unable to modify reservation.");
                        } else {
                            System.out.println("Reservation updated.");
                        }

                    } else if (choice.equals("3")) {

                        Reservation reservation = service.cancelReservation(reservationId);

                        if (reservation == null) {
                            System.out.println("Unable to cancel reservation.");
                        } else {
                            System.out.println("Reservation cancelled.");
                        }

                    } else if (choice.equals("4")) {

                        Reservation reservation = service.checkIn(reservationId);

                        if (reservation == null) {
                            System.out.println("Unable to check in.");
                        } else {
                            System.out.println("Checked in successfully.");
                        }
                    }

                } else if (choice.equals("5")) {

                    List<Reservation> reservations = service.getStudentReservations(studentId);

                    if (reservations.isEmpty()) {
                        System.out.println("No reservations found.");
                    }

                    for (Reservation reservation : reservations) {
                        System.out.println("--------------------------------");
                        System.out.println("ID: " + reservation.getReservationId());
                        System.out.println("Room: " + reservation.getRoomId());
                        System.out.println("Start: " + reservation.getStartTime());
                        System.out.println("End: " + reservation.getEndTime());
                        System.out.println("Status: " + reservation.getStatus());
                    }

                } else if (choice.equals("6")) {
                    break;
                } else {
                    System.out.println("Invalid choice.");
                }

            } catch (NumberFormatException | DateTimeException e) {
                System.out.println("Invalid hour. Enter a number between 0 and 23.");
            }
        }
    }

    private void staffMenu() {

        while (true) {
            System.out.println("\n--------------------------------");
            System.out.println("Library Staff Menu");
            System.out.println("--------------------------------");
            System.out.println("1. View study rooms");
            System.out.println("2. Mark room unavailable");
            System.out.println("3. Back");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {

                for (StudyRoom room : service.getRooms()) {
                    System.out.println(room.getRoomId() + " - Available: " + room.isAvailable());
                }

            } else if (choice.equals("2")) {

                for (StudyRoom room : service.getRooms()) {
                    System.out.println(room.getRoomId() + " - Available: " + room.isAvailable());
                }

                System.out.print("Enter room ID: ");
                String roomId = scanner.nextLine();

                StudyRoom room = service.markRoomUnavailable(roomId);

                if (room == null) {
                    System.out.println("Room not found.");
                } else {
                    System.out.println("Room marked unavailable.");
                }

            } else if (choice.equals("3")) {
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}