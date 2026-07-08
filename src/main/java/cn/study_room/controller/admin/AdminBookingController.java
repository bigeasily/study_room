package cn.study_room.controller.admin;

import cn.study_room.dto.response.ApiResult;
import cn.study_room.dto.response.BookingResponse;
import cn.study_room.entity.Booking;
import cn.study_room.enums.BookingStatus;
import cn.study_room.repository.BookingRepository;
import cn.study_room.repository.StudentRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/bookings")
public class AdminBookingController {

    private final BookingRepository bookingRepository;
    private final StudentRepository studentRepository;

    public AdminBookingController(BookingRepository bookingRepository,
                                  StudentRepository studentRepository) {
        this.bookingRepository = bookingRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public ApiResult<List<BookingResponse>> listBookings() {
        return ApiResult.success(bookingRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(BookingResponse::from).collect(Collectors.toList()));
    }

    @GetMapping("/active")
    public ApiResult<List<BookingResponse>> listActive() {
        LocalDate today = LocalDate.now();
        return ApiResult.success(bookingRepository.findActiveByDate(today.atStartOfDay()).stream()
                .map(BookingResponse::from).collect(Collectors.toList()));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> cancelBooking(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));
        booking.setStatus(BookingStatus.CANCELLED.getCode());
        bookingRepository.save(booking);
        return ApiResult.success();
    }

    @GetMapping("/stats/daily")
    public ApiResult<List<Map<String, Object>>> dailyStats() {
        LocalDateTime since = LocalDateTime.now().minusDays(30);
        List<Object[]> data = bookingRepository.countByDay(since);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : data) {
            Map<String, Object> m = new HashMap<>();
            m.put("date", row[0].toString());
            m.put("count", ((Number) row[1]).longValue());
            result.add(m);
        }
        return ApiResult.success(result);
    }

    @GetMapping("/stats/rooms")
    public ApiResult<List<Map<String, Object>>> roomStats() {
        List<Object[]> data = bookingRepository.countByRoom();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : data) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", row[0].toString());
            m.put("count", ((Number) row[1]).longValue());
            result.add(m);
        }
        return ApiResult.success(result);
    }

    @GetMapping("/stats/violations")
    public ApiResult<List<Map<String, Object>>> violationStats() {
        List<Object[]> data = bookingRepository.countViolations();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : data) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", row[0].toString());
            m.put("count", ((Number) row[1]).longValue());
            result.add(m);
        }
        return ApiResult.success(result);
    }
}
