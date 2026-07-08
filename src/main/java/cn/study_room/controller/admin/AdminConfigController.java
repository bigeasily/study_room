package cn.study_room.controller.admin;

import cn.study_room.dto.response.ApiResult;
import cn.study_room.service.SystemConfigService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/settings")
public class AdminConfigController {

    private final SystemConfigService configService;

    public AdminConfigController(SystemConfigService configService) {
        this.configService = configService;
    }

    @GetMapping("/sign-code-interval")
    public ApiResult<Map<String, Object>> getInterval() {
        return ApiResult.success(Map.of(
                "intervalMinutes", configService.get("signCodeIntervalMinutes", 180)
        ));
    }

    @PutMapping("/sign-code-interval")
    public ApiResult<Map<String, Object>> updateInterval(@RequestBody Map<String, Object> body) {
        Object value = body.get("intervalMinutes");
        if (value == null) {
            return ApiResult.error("intervalMinutes 不能为空");
        }
        int minutes = ((Number) value).intValue();
        if (minutes < 1) {
            return ApiResult.error("刷新间隔不能小于 1 分钟");
        }
        configService.set("signCodeIntervalMinutes", minutes);
        return ApiResult.success(Map.of("intervalMinutes", minutes));
    }
}
