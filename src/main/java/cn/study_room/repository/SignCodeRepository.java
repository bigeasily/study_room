package cn.study_room.repository;

import cn.study_room.entity.SignCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SignCodeRepository extends JpaRepository<SignCode, Long> {
    Optional<SignCode> findTopByOrderByCreatedAtDesc();
    Optional<SignCode> findTopByRoomIdOrderByCreatedAtDesc(Long roomId);
}
