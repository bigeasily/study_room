package cn.study_room.controller;

import cn.study_room.dto.request.LoginRequest;
import cn.study_room.dto.request.PasswordUpdateRequest;
import cn.study_room.dto.request.RegisterRequest;
import cn.study_room.dto.response.ApiResult;
import cn.study_room.dto.response.LoginResponse;
import cn.study_room.security.JwtUserDetails;
import cn.study_room.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResult<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResult.success(authService.login(request));
    }

    @PostMapping("/register")
    public ApiResult<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResult.success();
    }

    @PutMapping("/password")
    public ApiResult<Void> updatePassword(@AuthenticationPrincipal JwtUserDetails userDetails,
                                          @Valid @RequestBody PasswordUpdateRequest request) {
        authService.updatePassword(userDetails.getUserId(), request);
        return ApiResult.success();
    }

    @GetMapping("/profile")
    public ApiResult<Map<String, Object>> getProfile(@AuthenticationPrincipal JwtUserDetails userDetails) {
        return ApiResult.success(authService.getProfile(userDetails.getUserId()));
    }

    @PutMapping("/profile")
    public ApiResult<Void> updateProfile(@AuthenticationPrincipal JwtUserDetails userDetails,
                                         @RequestBody Map<String, Object> body) {
        authService.updateProfile(userDetails.getUserId(), body);
        return ApiResult.success();
    }
}
