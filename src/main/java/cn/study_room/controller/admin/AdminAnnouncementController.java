package cn.study_room.controller.admin;

import cn.study_room.dto.response.AnnouncementResponse;
import cn.study_room.dto.response.ApiResult;
import cn.study_room.service.AnnouncementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/announcements")
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    public AdminAnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ApiResult<List<AnnouncementResponse>> listAnnouncements() {
        return ApiResult.success(announcementService.getAllAnnouncements().stream()
                .map(AnnouncementResponse::from).collect(Collectors.toList()));
    }

    @PostMapping
    @SuppressWarnings("unchecked")
    public ApiResult<AnnouncementResponse> createAnnouncement(@RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        String content = (String) body.get("content");
        Boolean isPinned = body.get("isPinned") != null ? (Boolean) body.get("isPinned") : false;
        return ApiResult.success(AnnouncementResponse.from(
                announcementService.createAnnouncement(title, content, isPinned)));
    }

    @PutMapping("/{id}")
    @SuppressWarnings("unchecked")
    public ApiResult<AnnouncementResponse> updateAnnouncement(@PathVariable Long id,
                                                               @RequestBody Map<String, Object> body) {
        String title = (String) body.get("title");
        String content = (String) body.get("content");
        Boolean isActive = body.get("isActive") != null ? (Boolean) body.get("isActive") : null;
        Boolean isPinned = body.get("isPinned") != null ? (Boolean) body.get("isPinned") : null;
        return ApiResult.success(AnnouncementResponse.from(
                announcementService.updateAnnouncement(id, title, content, isActive, isPinned)));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> deleteAnnouncement(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return ApiResult.success();
    }
}
