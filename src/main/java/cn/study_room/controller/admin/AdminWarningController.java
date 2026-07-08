package cn.study_room.controller.admin;

import cn.study_room.dto.response.ApiResult;
import cn.study_room.dto.response.WarningResponse;
import cn.study_room.service.WarningService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/warnings")
public class AdminWarningController {

    private final WarningService warningService;

    public AdminWarningController(WarningService warningService) {
        this.warningService = warningService;
    }

    @GetMapping
    public ApiResult<List<WarningResponse>> listWarnings() {
        return ApiResult.success(warningService.getAllWarnings());
    }

    @PostMapping
    public ApiResult<WarningResponse> createWarning(@RequestBody Map<String, Object> body) {
        Long studentId = Long.valueOf(body.get("studentId").toString());
        String title = (String) body.get("title");
        String content = (String) body.get("content");
        return ApiResult.success(warningService.createWarning(studentId, title, content));
    }
}
