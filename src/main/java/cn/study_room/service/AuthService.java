package cn.study_room.service;

import cn.study_room.dto.request.LoginRequest;
import cn.study_room.dto.request.PasswordUpdateRequest;
import cn.study_room.dto.request.RegisterRequest;
import cn.study_room.dto.response.LoginResponse;
import cn.study_room.entity.Student;
import cn.study_room.repository.StudentRepository;
import cn.study_room.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(StudentRepository studentRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public LoginResponse login(LoginRequest request) {
        Student student = studentRepository.findByName(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("账号或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), student.getPassword())) {
            throw new IllegalArgumentException("账号或密码错误");
        }

        if (!student.getIsActive()) {
            throw new IllegalArgumentException("账号已被禁用");
        }

        String token = jwtTokenProvider.generateToken(student.getId(), student.getName(), "STUDENT");
        return new LoginResponse(token, "STUDENT", student.getName(), student.getId());
    }

    public void register(RegisterRequest request) {
        if (studentRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("用户已存在");
        }

        Student student = new Student();
        student.setName(request.getName());
        student.setPassword(passwordEncoder.encode(request.getPassword()));
        student.setPhone(request.getPhone());
        student.setEmail(request.getEmail());
        student.setPhoto(request.getPhoto() != null ? request.getPhoto() : "");
        studentRepository.save(student);
    }

    public void updatePassword(Long studentId, PasswordUpdateRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));

        if (!passwordEncoder.matches(request.getOldPassword(), student.getPassword())) {
            throw new IllegalArgumentException("原密码错误");
        }

        student.setPassword(passwordEncoder.encode(request.getNewPassword()));
        studentRepository.save(student);
    }

    public Map<String, Object> getProfile(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("id", student.getId());
        result.put("name", student.getName());
        result.put("phone", student.getPhone());
        result.put("email", student.getEmail());
        result.put("gender", student.getGender());
        result.put("age", student.getAge());
        result.put("photo", student.getPhoto());
        result.put("createdAt", student.getCreatedAt());
        result.put("violationCount", student.getViolationCount());
        result.put("penaltyEnd", student.getPenaltyEnd());
        return result;
    }

    public void updateProfile(Long studentId, Map<String, Object> body) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));
        if (body.containsKey("phone")) student.setPhone((String) body.get("phone"));
        if (body.containsKey("email")) student.setEmail((String) body.get("email"));
        if (body.containsKey("gender")) student.setGender((String) body.get("gender"));
        if (body.containsKey("age")) student.setAge(body.get("age") instanceof Integer ? (Integer) body.get("age") : Integer.valueOf((String) body.get("age")));
        if (body.containsKey("photo")) student.setPhoto((String) body.get("photo"));
        studentRepository.save(student);
    }
}
