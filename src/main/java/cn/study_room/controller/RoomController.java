package cn.study_room.controller;

import cn.study_room.dto.response.ApiResult;
import cn.study_room.dto.response.RoomResponse;
import cn.study_room.service.RoomService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;
    private final cn.study_room.service.BookingService bookingService;

    public RoomController(RoomService roomService,
                          cn.study_room.service.BookingService bookingService) {
        this.roomService = roomService;
        this.bookingService = bookingService;
    }

    @GetMapping
    public ApiResult<List<RoomResponse>> listRooms() {
        return ApiResult.success(roomService.getActiveRooms());
    }

    @GetMapping("/{id}")
    public ApiResult<RoomResponse> getRoom(@PathVariable Long id) {
        return ApiResult.success(roomService.getRoomDetail(id));
    }

    @GetMapping("/{id}/seats")
    public ApiResult<Map<String, String>> getSeats(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") Integer dayOffset) {
        return ApiResult.success(bookingService.getSeatStatus(id, dayOffset));
    }
}
