package cn.study_room.dto.response;

import cn.study_room.entity.Room;

public class RoomResponse {

    private Long id;
    private String name;
    private Integer seatCount;
    private Integer availableCount;
    private String photo;
    private Boolean isActive;

    public static RoomResponse from(Room room, Integer availableCount) {
        RoomResponse r = new RoomResponse();
        r.id = room.getId();
        r.name = room.getName();
        r.seatCount = room.getSeatCount();
        r.availableCount = availableCount;
        r.photo = room.getPhoto();
        r.isActive = room.getIsActive();
        return r;
    }

    public static RoomResponse from(Room room) {
        return from(room, null);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getSeatCount() { return seatCount; }
    public void setSeatCount(Integer seatCount) { this.seatCount = seatCount; }
    public Integer getAvailableCount() { return availableCount; }
    public void setAvailableCount(Integer availableCount) { this.availableCount = availableCount; }
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
