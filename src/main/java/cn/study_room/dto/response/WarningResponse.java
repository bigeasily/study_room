package cn.study_room.dto.response;

import cn.study_room.entity.Warning;

import java.time.LocalDateTime;

public class WarningResponse {

    private Long id;
    private String studentName;
    private String title;
    private String content;
    private LocalDateTime createdAt;

    public static WarningResponse from(Warning w) {
        WarningResponse r = new WarningResponse();
        r.id = w.getId();
        r.studentName = w.getStudent().getName();
        r.title = w.getTitle();
        r.content = w.getContent();
        r.createdAt = w.getCreatedAt();
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
