package cn.study_room.service;

import cn.study_room.dto.response.WarningResponse;
import cn.study_room.entity.Student;
import cn.study_room.entity.Warning;
import cn.study_room.repository.StudentRepository;
import cn.study_room.repository.WarningRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WarningService {

    private final WarningRepository warningRepository;
    private final StudentRepository studentRepository;

    public WarningService(WarningRepository warningRepository,
                          StudentRepository studentRepository) {
        this.warningRepository = warningRepository;
        this.studentRepository = studentRepository;
    }

    public List<WarningResponse> getMyWarnings(Long studentId) {
        return warningRepository.findByStudentIdAndIsActiveTrue(studentId).stream()
                .map(WarningResponse::from)
                .collect(Collectors.toList());
    }

    public List<WarningResponse> getAllWarnings() {
        return warningRepository.findByIsActiveTrueOrderByCreatedAtDesc().stream()
                .map(WarningResponse::from)
                .collect(Collectors.toList());
    }

    public WarningResponse createWarning(Long studentId, String title, String content) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("学生不存在"));

        Warning warning = new Warning();
        warning.setStudent(student);
        warning.setTitle(title);
        warning.setContent(content);
        warning = warningRepository.save(warning);

        return WarningResponse.from(warning);
    }
}
