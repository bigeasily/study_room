package cn.study_room.dto.request;

import jakarta.validation.constraints.NotNull;

public class BookingRequest {

    @NotNull
    private Long roomId;

    @NotNull
    private Integer seatNumber;

    private Integer dayOffset;

    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public Integer getSeatNumber() { return seatNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }
    public Integer getDayOffset() { return dayOffset; }
    public void setDayOffset(Integer dayOffset) { this.dayOffset = dayOffset; }
}
