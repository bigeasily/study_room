package cn.study_room.controller;

import cn.study_room.dto.response.AnnouncementResponse;
import cn.study_room.dto.response.ApiResult;
import cn.study_room.service.AnnouncementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ApiResult<List<AnnouncementResponse>> getAnnouncements() {
        return ApiResult.success(announcementService.getActiveAnnouncements());
    }
}
