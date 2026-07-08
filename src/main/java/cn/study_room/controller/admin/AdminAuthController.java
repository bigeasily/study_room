package cn.study_room.controller.admin;

import cn.study_room.dto.request.LoginRequest;
import cn.study_room.dto.response.ApiResult;
import cn.study_room.dto.response.LoginResponse;
import cn.study_room.service.AdminAuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/login")
    public ApiResult<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResult.success(adminAuthService.login(request));
    }
}
