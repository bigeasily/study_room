package cn.study_room.service;

import cn.study_room.dto.response.AnnouncementResponse;
import cn.study_room.entity.Announcement;
import cn.study_room.repository.AnnouncementRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    public AnnouncementService(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    public List<AnnouncementResponse> getActiveAnnouncements() {
        return announcementRepository.findByIsActiveTrueOrderByIsPinnedDescCreatedAtDesc().stream()
                .map(AnnouncementResponse::from)
                .collect(Collectors.toList());
    }

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }

    public Announcement createAnnouncement(String title, String content, Boolean isPinned) {
        Announcement a = new Announcement();
        a.setTitle(title);
        a.setContent(content);
        a.setIsPinned(isPinned != null && isPinned);
        return announcementRepository.save(a);
    }

    public Announcement updateAnnouncement(Long id, String title, String content, Boolean isActive, Boolean isPinned) {
        Announcement a = announcementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("公告不存在"));
        if (title != null) a.setTitle(title);
        if (content != null) a.setContent(content);
        if (isActive != null) a.setIsActive(isActive);
        if (isPinned != null) a.setIsPinned(isPinned);
        return announcementRepository.save(a);
    }

    public void deleteAnnouncement(Long id) {
        Announcement a = announcementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("公告不存在"));
        a.setIsActive(false);
        announcementRepository.save(a);
    }
}
