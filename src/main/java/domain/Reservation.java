package domain;

import java.time.LocalDateTime;

public class Reservation {
    private ReservationStatus status;
    private ReservationState state;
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
        setStatus(status);
    }

    //update status and corresponding state
    private void setStatus(ReservationStatus status) {
        this.status = status;

        if (status == ReservationStatus.CONFIRMED) {
            state = new ConfirmedState();
        } else if (status == ReservationStatus.CANCELLED) {
            state = new CancelledState();
        } else if (status == ReservationStatus.CHECKED_IN) {
            state = new CheckedInState();
        }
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

    public boolean modify(String roomId, LocalDateTime startTime,
                          LocalDateTime endTime) {

        if (!state.canModify()) {
            return false;
        }

        this.roomId = roomId;
        this.startTime = startTime;
        this.endTime = endTime;

        return true;
    }

    public boolean cancel() {

        //If current state does not allow to cancel, return false
        if (!state.canCancel()) {
            return false;
        }

        setStatus(ReservationStatus.CANCELLED);

        return true;
    }

    public boolean checkIn() {

        if (!state.canCheckIn()) {
            return false;
        }

        setStatus(ReservationStatus.CHECKED_IN);

        return true;
    }
}
