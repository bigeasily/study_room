package cn.study_room.repository;

import cn.study_room.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findByIsActiveTrueOrderByIsPinnedDescCreatedAtDesc();
}
