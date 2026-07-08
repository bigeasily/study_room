package cn.study_room.controller;

import cn.study_room.dto.response.ApiResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    @PostMapping
    public ApiResult<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ApiResult.error("文件不能为空");
        }

        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();

        String ext = "";
        int dot = file.getOriginalFilename().lastIndexOf('.');
        if (dot > 0) ext = file.getOriginalFilename().substring(dot);

        String filename = UUID.randomUUID().toString().replace("-", "") + ext;

        try {
            file.transferTo(new File(UPLOAD_DIR + filename));
        } catch (IOException e) {
            return ApiResult.error("上传失败: " + e.getMessage());
        }

        return ApiResult.success(Map.of("filename", filename, "url", "/uploads/" + filename));
    }
}
