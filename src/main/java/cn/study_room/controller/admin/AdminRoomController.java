package cn.study_room.controller.admin;

import cn.study_room.dto.response.ApiResult;
import cn.study_room.dto.response.RoomResponse;
import cn.study_room.entity.Room;
import cn.study_room.service.RoomService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/rooms")
public class AdminRoomController {

    private final RoomService roomService;

    public AdminRoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public ApiResult<List<RoomResponse>> listRooms() {
        return ApiResult.success(roomService.getAllRooms().stream()
                .map(RoomResponse::from).collect(Collectors.toList()));
    }

    @PostMapping
    public ApiResult<RoomResponse> createRoom(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        Integer seatCount = (Integer) body.get("seatCount");
        String photo = (String) body.get("photo");
        return ApiResult.success(RoomResponse.from(roomService.createRoom(name, seatCount, photo)));
    }

    @PutMapping("/{id}")
    public ApiResult<RoomResponse> updateRoom(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        Integer seatCount = (Integer) body.get("seatCount");
        String photo = (String) body.get("photo");
        Boolean isActive = body.get("isActive") != null ? (Boolean) body.get("isActive") : null;
        return ApiResult.success(RoomResponse.from(
                roomService.updateRoom(id, name, seatCount, photo, isActive)));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ApiResult.success();
    }
}
