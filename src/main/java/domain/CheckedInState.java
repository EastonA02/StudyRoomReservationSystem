package domain;

public class CheckedInState implements ReservationState {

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