package cn.study_room.controller.admin;

import cn.study_room.dto.response.ApiResult;
import cn.study_room.entity.Student;
import cn.study_room.repository.StudentRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/students")
public class AdminStudentController {

    private final StudentRepository studentRepository;

    public AdminStudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public ApiResult<List<Student>> listStudents() {
        return ApiResult.success(studentRepository.findAll());
    }

    @PutMapping("/{id}")
    public ApiResult<Void> updateStudent(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));
        if (body.containsKey("phone")) student.setPhone((String) body.get("phone"));
        if (body.containsKey("email")) student.setEmail((String) body.get("email"));
        if (body.containsKey("gender")) student.setGender((String) body.get("gender"));
        if (body.containsKey("age")) student.setAge(body.get("age") instanceof Integer ? (Integer) body.get("age") : null);
        if (body.containsKey("isActive")) student.setIsActive((Boolean) body.get("isActive"));
        studentRepository.save(student);
        return ApiResult.success();
    }
}
