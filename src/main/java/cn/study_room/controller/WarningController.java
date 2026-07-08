package cn.study_room.controller;

import cn.study_room.dto.response.ApiResult;
import cn.study_room.dto.response.WarningResponse;
import cn.study_room.security.JwtUserDetails;
import cn.study_room.service.WarningService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warnings")
public class WarningController {

    private final WarningService warningService;

    public WarningController(WarningService warningService) {
        this.warningService = warningService;
    }

    @GetMapping
    public ApiResult<List<WarningResponse>> getMyWarnings(@AuthenticationPrincipal JwtUserDetails userDetails) {
        return ApiResult.success(warningService.getMyWarnings(userDetails.getUserId()));
    }
}
