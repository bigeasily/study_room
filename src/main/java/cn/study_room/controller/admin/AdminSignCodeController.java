package cn.study_room.controller.admin;

import cn.study_room.dto.response.ApiResult;
import cn.study_room.entity.Room;
import cn.study_room.entity.SignCode;
import cn.study_room.repository.SignCodeRepository;
import cn.study_room.repository.RoomRepository;
import cn.study_room.service.RoomService;
import cn.study_room.service.SignCodeService;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/sign-codes")
public class AdminSignCodeController {

    private final SignCodeService signCodeService;
    private final RoomService roomService;
    private final RoomRepository roomRepository;
    private final SignCodeRepository signCodeRepository;

    public AdminSignCodeController(SignCodeService signCodeService, RoomService roomService,
                                   RoomRepository roomRepository, SignCodeRepository signCodeRepository) {
        this.signCodeService = signCodeService;
        this.roomService = roomService;
        this.roomRepository = roomRepository;
        this.signCodeRepository = signCodeRepository;
    }

    @GetMapping
    public ApiResult<List<Map<String, Object>>> listCodes() {
        List<Room> rooms = roomRepository.findByIsActiveTrue();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Room room : rooms) {
            Map<String, Object> item = new HashMap<>();
            item.put("roomId", room.getId());
            item.put("roomName", room.getName());
            String code = signCodeService.getLatestCodeForRoom(room.getId());
            item.put("code", code != null ? code : "未生成");
            result.add(item);
        }
        return ApiResult.success(result);
    }

    @PostMapping
    public ApiResult<Map<String, Object>> generateCode(@RequestParam(required = false) Long roomId) {
        Room room;
        if (roomId != null) {
            room = roomService.getRoomById(roomId);
        } else {
            room = roomService.getActiveRooms().stream().findFirst()
                    .map(r -> roomService.getRoomById(r.getId()))
                    .orElseThrow(() -> new IllegalArgumentException("没有可用的自习室"));
        }

        SignCode signCode = signCodeService.generateCode(room);
        Map<String, Object> result = new HashMap<>();
        result.put("code", signCode.getCode());
        result.put("id", signCode.getId());
        result.put("roomId", room.getId());
        result.put("roomName", room.getName());
        result.put("createdAt", signCode.getCreatedAt());
        return ApiResult.success(result);
    }
}
