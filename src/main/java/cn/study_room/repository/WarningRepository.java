package cn.study_room.repository;

import cn.study_room.entity.Warning;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WarningRepository extends JpaRepository<Warning, Long> {
    List<Warning> findByStudentIdAndIsActiveTrue(Long studentId);
    List<Warning> findByIsActiveTrueOrderByCreatedAtDesc();
}
