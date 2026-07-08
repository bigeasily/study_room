package cn.study_room.service;

import cn.study_room.dto.request.LoginRequest;
import cn.study_room.dto.response.LoginResponse;
import cn.study_room.entity.Admin;
import cn.study_room.repository.AdminRepository;
import cn.study_room.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AdminAuthService(AdminRepository adminRepository,
                            PasswordEncoder passwordEncoder,
                            JwtTokenProvider jwtTokenProvider) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public LoginResponse login(LoginRequest request) {
        Admin admin = adminRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("账号或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new IllegalArgumentException("账号或密码错误");
        }

        if (!admin.getIsActive()) {
            throw new IllegalArgumentException("账号已被禁用");
        }

        String token = jwtTokenProvider.generateToken(admin.getId(), admin.getUsername(), "ADMIN");
        return new LoginResponse(token, "ADMIN", admin.getUsername(), admin.getId());
    }
}
