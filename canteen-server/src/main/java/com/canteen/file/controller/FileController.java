package com.canteen.file.controller;

import com.canteen.common.response.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/gif");
    private static final long MAX_SIZE = 5 * 1024 * 1024;

    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) return Result.error(400, "文件为空");
        if (file.getSize() > MAX_SIZE) return Result.error(400, "文件大小不能超过5MB");
        if (!ALLOWED_TYPES.contains(file.getContentType()))
            return Result.error(400, "仅支持 jpg/png/gif 格式");

        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String dirPath = uploadPath + "/" + dateDir;
        File dir = new File(dirPath);
        if (!dir.exists()) dir.mkdirs();

        String ext = file.getOriginalFilename() != null
                ? file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'))
                : ".jpg";
        String filename = UUID.randomUUID().toString() + ext;
        File dest = new File(dir, filename);
        file.transferTo(dest);

        String url = "/uploads/" + dateDir + "/" + filename;
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("url", url);
        data.put("filename", file.getOriginalFilename());
        data.put("size", file.getSize());
        return Result.success(data);
    }
}
