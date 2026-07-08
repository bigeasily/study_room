package cn.study_room.controller.admin;

import cn.study_room.dto.response.ApiResult;
import cn.study_room.enums.BookingStatus;
import cn.study_room.repository.BookingRepository;
import cn.study_room.repository.StudentRepository;
import cn.study_room.repository.RoomRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {

    private final BookingRepository bookingRepository;
    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;

    public DashboardController(BookingRepository bookingRepository,
                               StudentRepository studentRepository,
                               RoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.studentRepository = studentRepository;
        this.roomRepository = roomRepository;
    }

    @GetMapping("/stats")
    public ApiResult<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("studentCount", studentRepository.count());
        stats.put("roomCount", roomRepository.count());
        stats.put("bookingCount", bookingRepository.count());
        stats.put("checkedInCount", bookingRepository.countByStatus(
                BookingStatus.CHECKED_IN.getCode()));
        stats.put("activeBookings", bookingRepository.countByStatus(
                BookingStatus.BOOKED.getCode()));
        return ApiResult.success(stats);
    }
}
