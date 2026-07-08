package cn.study_room.entity;

import cn.study_room.enums.PeriodType;
import cn.study_room.enums.BookingStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "students_id")
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    @Column(name = "number", nullable = false)
    private Integer seatNumber;

    @Column(nullable = false)
    private Integer period;

    @Column(name = "is_active", nullable = false)
    private Integer status;

    @Column(name = "booking_date")
    private LocalDateTime bookingDate;

    @Column(name = "leave_time")
    private LocalDateTime leaveTime;

    @Column(name = "checkin_time")
    private LocalDateTime checkinTime;

    @Column(name = "study_minutes")
    private Integer studyMinutes;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Version
    private Integer version;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public Integer getSeatNumber() { return seatNumber; }
    public void setSeatNumber(Integer seatNumber) { this.seatNumber = seatNumber; }
    public Integer getPeriod() { return period; }
    public void setPeriod(Integer period) { this.period = period; }
    public PeriodType getPeriodEnum() { return PeriodType.fromCode(period); }
    public void setPeriodEnum(PeriodType period) { this.period = period.getCode(); }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public BookingStatus getStatusEnum() { return BookingStatus.fromCode(status); }
    public void setStatusEnum(BookingStatus status) { this.status = status.getCode(); }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }
    public LocalDateTime getLeaveTime() { return leaveTime; }
    public void setLeaveTime(LocalDateTime leaveTime) { this.leaveTime = leaveTime; }
    public LocalDateTime getCheckinTime() { return checkinTime; }
    public void setCheckinTime(LocalDateTime checkinTime) { this.checkinTime = checkinTime; }
    public Integer getStudyMinutes() { return studyMinutes; }
    public void setStudyMinutes(Integer studyMinutes) { this.studyMinutes = studyMinutes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
}
