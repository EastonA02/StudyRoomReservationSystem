package domain;

public class CancelledState implements ReservationState {

    @Override
    public boolean canModify() {
        return false;
    }

    @Override
    public boolean canCancel() {
        return false;
    }

    @Override
    public boolean canCheckIn() {
        return false;
    }
}