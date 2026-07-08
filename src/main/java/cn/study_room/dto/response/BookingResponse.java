package cn.study_room.dto.response;

import cn.study_room.entity.Booking;
import cn.study_room.enums.BookingStatus;

import java.time.LocalDateTime;

public class BookingResponse {

    private Long id;
    private Long roomId;
    private String roomName;
    private String studentName;
    private Integer seatNumber;
    private String status;
    private Integer statusCode;
    private LocalDateTime bookingDate;
    private LocalDateTime createdAt;
    private LocalDateTime leaveTime;
    private LocalDateTime checkinTime;
    private Integer studyMinutes;

    public static BookingResponse from(Booking booking) {
        BookingResponse r = new BookingResponse();
        r.id = booking.getId();
        r.roomId = booking.getRoom().getId();
        r.roomName = booking.getRoom().getName();
        r.studentName = booking.getStudent().getName();
        r.seatNumber = booking.getSeatNumber();
        r.statusCode = booking.getStatus();
        r.status = BookingStatus.fromCode(booking.getStatus()).getDisplay();
        r.bookingDate = booking.getBookingDate();
        r.createdAt = booking.getCreatedAt();
        r.leaveTime = booking.getLeaveTime();
        r.checkinTime = booking.getCheckinTime();
        r.studyMinutes = booking.getStudyMinutes();
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public Integer getSeatNumber() { return seatNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getStatusCode() { return statusCode; }
    public void setStatusCode(Integer statusCode) { this.statusCode = statusCode; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getLeaveTime() { return leaveTime; }
    public void setLeaveTime(LocalDateTime leaveTime) { this.leaveTime = leaveTime; }
    public LocalDateTime getCheckinTime() { return checkinTime; }
    public void setCheckinTime(LocalDateTime checkinTime) { this.checkinTime = checkinTime; }
    public Integer getStudyMinutes() { return studyMinutes; }
    public void setStudyMinutes(Integer studyMinutes) { this.studyMinutes = studyMinutes; }
}
