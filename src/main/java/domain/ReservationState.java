package domain;

public interface ReservationState {

    //state will determine which operation reservation can perform
    boolean canModify();

    boolean canCancel();

    boolean canCheckIn();
}
