package cn.study_room.service;

import cn.study_room.dto.request.BookingRequest;
import cn.study_room.dto.response.BookingResponse;
import cn.study_room.entity.Booking;
import cn.study_room.entity.Room;
import cn.study_room.entity.Student;
import cn.study_room.enums.BookingStatus;
import cn.study_room.repository.BookingRepository;
import cn.study_room.repository.SignCodeRepository;
import cn.study_room.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final StudentRepository studentRepository;
    private final RoomService roomService;
    private final SignCodeRepository signCodeRepository;

    public BookingService(BookingRepository bookingRepository,
                          StudentRepository studentRepository,
                          RoomService roomService,
                          SignCodeRepository signCodeRepository) {
        this.bookingRepository = bookingRepository;
        this.studentRepository = studentRepository;
        this.roomService = roomService;
        this.signCodeRepository = signCodeRepository;
    }

    /**
     * 查询某自习室某天的座位状态
     */
    public Map<String, String> getSeatStatus(Long roomId, Integer dayOffset) {
        Room room = roomService.getRoomById(roomId);
        LocalDate date = LocalDate.now().plusDays(dayOffset != null ? dayOffset : 0);
        LocalDateTime bookingDate = date.atStartOfDay();

        List<Booking> occupied = bookingRepository.findOccupiedSeats(roomId, bookingDate);
        Set<Integer> occupiedSeats = occupied.stream()
                .map(Booking::getSeatNumber)
                .collect(Collectors.toSet());

        Map<String, String> result = new LinkedHashMap<>();
        for (int i = 1; i <= room.getSeatCount(); i++) {
            result.put(String.valueOf(i), occupiedSeats.contains(i) ? "occupied" : "free");
        }
        return result;
    }

    /**
     * 创建预约（全天占用，直到签退才释放）
     */
    @Transactional
    public BookingResponse createBooking(Long studentId, BookingRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));

        // 检查违约惩罚期
        if (student.getPenaltyEnd() != null && student.getPenaltyEnd().isAfter(LocalDateTime.now())) {
            String until = student.getPenaltyEnd().toString().replace("T", " ").substring(0, 16);
            throw new IllegalArgumentException("因违约已限制预约权限至 " + until);
        }

        Room room = roomService.getRoomById(request.getRoomId());
        LocalDate date = LocalDate.now().plusDays(request.getDayOffset() != null ? request.getDayOffset() : 0);
        LocalDateTime bookingDate = date.atStartOfDay();

        // 检查该学生当天是否已有预约
        List<Booking> existing = bookingRepository.findStudentBookingByDate(studentId, bookingDate);
        if (!existing.isEmpty()) {
            throw new IllegalArgumentException("你今天已有预约，请签退后再预约新座位");
        }

        // 检查该座位当天是否已被预约
        List<Booking> occupied = bookingRepository.findOccupiedSeats(request.getRoomId(), bookingDate);
        boolean alreadyTaken = occupied.stream()
                .anyMatch(b -> b.getSeatNumber().equals(request.getSeatNumber()));
        if (alreadyTaken) {
            throw new IllegalArgumentException("该座位已被预约");
        }

        Booking booking = new Booking();
        booking.setStudent(student);
        booking.setRoom(room);
        booking.setSeatNumber(request.getSeatNumber());
        booking.setPeriod(0); // 全天模式，period 设为 0
        booking.setStatus(BookingStatus.BOOKED.getCode());
        booking.setBookingDate(bookingDate);
        booking = bookingRepository.save(booking);

        return BookingResponse.from(booking);
    }

    /**
     * 获取学生的预约记录
     */
    public List<BookingResponse> getMyBookings(Long studentId) {
        return bookingRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(BookingResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 取消预约
     */
    public void cancelBooking(Long bookingId, Long studentId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));

        if (!booking.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("无权操作该预约");
        }

        if (booking.getStatus() == BookingStatus.CHECKED_IN.getCode()
                || booking.getStatus() == BookingStatus.FINISHED.getCode()) {
            throw new IllegalArgumentException("已签到或已签退的预约无法取消");
        }

        booking.setStatus(BookingStatus.CANCELLED.getCode());
        bookingRepository.save(booking);
    }

    /**
     * 签到码签到
     */
    public void signIn(Long studentId, String signCode) {
        LocalDate today = LocalDate.now();
        LocalDateTime bookingDate = today.atStartOfDay();

        List<Booking> bookings = bookingRepository.findStudentBookingByDate(studentId, bookingDate);
        if (bookings.isEmpty()) {
            throw new IllegalArgumentException("你今天没有预约");
        }

        Booking booking = bookings.get(0);

        // 如果已签到，则执行签退（扫码可逆）
        if (booking.getStatus() == BookingStatus.CHECKED_IN.getCode()) {
            finishSeat(booking.getId(), studentId);
            return;
        }

        // 验证签到码
        String roomCode = signCodeRepository.findTopByRoomIdOrderByCreatedAtDesc(booking.getRoom().getId())
                .map(sc -> sc.getCode())
                .orElseThrow(() -> new IllegalArgumentException("该自习室暂无签到码，请联系管理员生成"));

        if (!roomCode.equals(signCode)) {
            throw new IllegalArgumentException("签到码错误");
        }

        booking.setStatus(BookingStatus.CHECKED_IN.getCode());
        booking.setCheckinTime(LocalDateTime.now());
        bookingRepository.save(booking);
    }

    /**
     * 签退（释放座位）
     */
    public void finishSeat(Long bookingId, Long studentId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));

        if (!booking.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("无权操作");
        }

        if (booking.getStatus() != BookingStatus.CHECKED_IN.getCode()
                && booking.getStatus() != BookingStatus.LEAVE.getCode()) {
            throw new IllegalArgumentException("当前状态无法签退");
        }

        if (booking.getCheckinTime() != null) {
            long mins = Duration.between(booking.getCheckinTime(), LocalDateTime.now()).toMinutes();
            booking.setStudyMinutes((int) Math.max(mins, 0));
        }
        booking.setStatus(BookingStatus.FINISHED.getCode());
        bookingRepository.save(booking);
    }

    /**
     * 暂离
     */
    public void leaveSeat(Long bookingId, Long studentId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));

        if (!booking.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("无权操作");
        }

        if (booking.getStatus() != BookingStatus.CHECKED_IN.getCode()) {
            throw new IllegalArgumentException("当前状态无法暂离");
        }

        booking.setStatus(BookingStatus.LEAVE.getCode());
        booking.setLeaveTime(LocalDateTime.now());
        bookingRepository.save(booking);
    }

    /**
     * 暂离返回
     */
    public void backToSeat(Long bookingId, Long studentId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("预约不存在"));

        if (!booking.getStudent().getId().equals(studentId)) {
            throw new IllegalArgumentException("无权操作");
        }

        if (booking.getStatus() != BookingStatus.LEAVE.getCode()) {
            throw new IllegalArgumentException("当前未处于暂离状态");
        }

        booking.setStatus(BookingStatus.CHECKED_IN.getCode());
        booking.setLeaveTime(null);
        bookingRepository.save(booking);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public long countByStatus(Integer status) {
        return bookingRepository.countByStatus(status);
    }

    public Map<String, Object> getCurrentStudyInfo(Long studentId) {
        LocalDate today = LocalDate.now();
        List<Booking> bookings = bookingRepository.findStudentBookingByDate(studentId, today.atStartOfDay());
        if (bookings.isEmpty()) return Map.of("studying", false);

        Booking b = bookings.get(0);
        if (b.getCheckinTime() == null || (b.getStatus() != BookingStatus.CHECKED_IN.getCode()
                && b.getStatus() != BookingStatus.LEAVE.getCode())) {
            return Map.of("studying", false);
        }

        long minutes = Duration.between(b.getCheckinTime(), LocalDateTime.now()).toMinutes();
        Map<String, Object> result = new HashMap<>();
        result.put("studying", true);
        result.put("minutes", minutes);
        result.put("roomName", b.getRoom().getName());
        result.put("seatNumber", b.getSeatNumber());
        result.put("status", b.getStatus());
        return result;
    }

    public Map<String, Object> getCurrentSignCode(Long studentId) {
        LocalDate today = LocalDate.now();
        List<Booking> bookings = bookingRepository.findStudentBookingByDate(studentId, today.atStartOfDay());
        if (bookings.isEmpty()) return Map.of("hasBooking", false);

        Booking b = bookings.get(0);
        String code = signCodeRepository.findTopByRoomIdOrderByCreatedAtDesc(b.getRoom().getId())
                .map(sc -> sc.getCode())
                .orElse(null);

        Map<String, Object> result = new HashMap<>();
        result.put("hasBooking", true);
        result.put("roomName", b.getRoom().getName());
        result.put("seatNumber", b.getSeatNumber());
        result.put("signCode", code);
        result.put("status", b.getStatus());
        return result;
    }
}
