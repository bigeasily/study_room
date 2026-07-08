package cn.study_room.repository;

import cn.study_room.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByNameAndPassword(String name, String password);
    Optional<Student> findByName(String name);
    boolean existsByName(String name);
    List<Student> findByIsActiveTrue();
}
