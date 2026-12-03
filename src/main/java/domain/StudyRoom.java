package domain;

public class StudyRoom {
    private String roomId;
    private boolean isAvailable;

    public StudyRoom(String roomId, boolean isAvailable){
        this.roomId = roomId;
        this.isAvailable = isAvailable;
    }

    public String getRoomId(){
        return roomId;
    }

    public boolean isAvailable(){
        return isAvailable;
    }

    public void setAvailable(boolean available){
        this.isAvailable = available;
    }
}
