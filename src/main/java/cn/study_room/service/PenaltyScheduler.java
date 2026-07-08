package cn.study_room.service;

import cn.study_room.entity.Booking;
import cn.study_room.entity.Student;
import cn.study_room.enums.BookingStatus;
import cn.study_room.repository.BookingRepository;
import cn.study_room.repository.StudentRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class PenaltyScheduler {

    private final BookingRepository bookingRepository;
    private final StudentRepository studentRepository;

    public PenaltyScheduler(BookingRepository bookingRepository,
                            StudentRepository studentRepository) {
        this.bookingRepository = bookingRepository;
        this.studentRepository = studentRepository;
    }

    /**
     * 每分钟检查暂离超时
     */
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void checkLeaveTimeout() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(50);
        List<Booking> timeoutLeaves = bookingRepository.findByStatusAndLeaveTimeBefore(
                BookingStatus.LEAVE.getCode(), deadline);

        for (Booking booking : timeoutLeaves) {
            booking.setStatus(BookingStatus.FINISHED.getCode());
            booking.setLeaveTime(null);
            bookingRepository.save(booking);
            System.out.println("暂离超时释放座位: bookingId=" + booking.getId());
        }
    }

    /**
     * 每天凌晨 2 点检查违约 + 自动释放未签退座位
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void checkViolationsAndRelease() {
        LocalDate today = LocalDate.now();
        LocalDateTime yesterdayStart = today.minusDays(1).atStartOfDay();

        // 1. 释放昨天未签退的座位（CHECKED_IN 或 LEAVE → FINISHED）
        List<Booking> activeBookings = bookingRepository.findByDateAndStatusIn(
                yesterdayStart, List.of(
                        BookingStatus.CHECKED_IN.getCode(),
                        BookingStatus.LEAVE.getCode()));
        for (Booking booking : activeBookings) {
            if (booking.getCheckinTime() != null) {
                long mins = Duration.between(booking.getCheckinTime(), LocalDateTime.now()).toMinutes();
                booking.setStudyMinutes((int) Math.max(mins, 0));
            }
            booking.setStatus(BookingStatus.FINISHED.getCode());
            booking.setLeaveTime(null);
            bookingRepository.save(booking);
            System.out.println("凌晨自动释放过期座位: bookingId=" + booking.getId());
        }

        // 2. 昨天预约但未签到的 → MISSED + 累计违约
        List<Booking> missedBookings = bookingRepository.findByDateAndStatus(
                yesterdayStart, BookingStatus.BOOKED.getCode());

        for (Booking booking : missedBookings) {
            booking.setStatus(BookingStatus.MISSED.getCode());
            bookingRepository.save(booking);

            Student student = booking.getStudent();
            student.setViolationCount(student.getViolationCount() + 1);

            if (student.getViolationCount() >= 3) {
                student.setPenaltyEnd(LocalDateTime.now().plusDays(7));
                System.out.println("学生 " + student.getName() + " 已达 " + student.getViolationCount()
                        + " 次违约，限制预约至 " + student.getPenaltyEnd());
            }
            studentRepository.save(student);
        }
    }
}
