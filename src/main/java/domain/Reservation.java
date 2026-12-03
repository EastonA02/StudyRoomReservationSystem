package domain;

import java.time.LocalDateTime;

public class Reservation {
    private ReservationStatus status;
    private String reservationId;
    private String studentId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String roomId;

    public Reservation(String reservationId, String studentId, LocalDateTime startTime,
                       LocalDateTime endTime, String roomId, ReservationStatus status){
        this.reservationId = reservationId;
        this.studentId = studentId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.roomId = roomId;
        this.status = status;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getRoomId() {
        return roomId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void modify(String roomId, LocalDateTime startTime,
                       LocalDateTime endTime) {
        this.roomId = roomId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    public void checkIn() {
        this.status = ReservationStatus.CHECKED_IN;
    }
}
