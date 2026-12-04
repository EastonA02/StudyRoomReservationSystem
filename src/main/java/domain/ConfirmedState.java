package domain;

public class ConfirmedState implements ReservationState {

    @Override
    public boolean canModify() {
        return true;
    }

    @Override
    public boolean canCancel() {
        return true;
    }

    @Override
    public boolean canCheckIn() {
        return true;
    }
}