package com.danmaku.user.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Component
public class FileUtil {

    @Value("${file.upload.path:uploads}")
    private String uploadPath;

    @Value("${server.port:8081}")
    private int serverPort;

    private String getAccessUrl() {
        return "http://localhost:" + serverPort + "/" + uploadPath;
    }

    public String uploadFile(MultipartFile file, String subDir) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String projectRoot = System.getProperty("user.dir");
        String dateDir = new SimpleDateFormat("yyyyMMdd").format(new Date());
        String dirPath = projectRoot + File.separator + uploadPath + File.separator + subDir + File.separator + dateDir;

        Path path = Paths.get(dirPath);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

        Path filePath = path.resolve(newFilename);
        file.transferTo(filePath.toFile());

        return getAccessUrl() + "/" + subDir + "/" + dateDir + "/" + newFilename;
    }

    public String uploadAvatar(MultipartFile file) throws IOException {
        return uploadFile(file, "avatar");
    }

    public String uploadCover(MultipartFile file) throws IOException {
        return uploadFile(file, "cover");
    }

    public String uploadVideo(MultipartFile file) throws IOException {
        return uploadFile(file, "video");
    }

    public boolean deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return false;
        }

        try {
            String projectRoot = System.getProperty("user.dir");
            String relativePath = fileUrl.replace(getAccessUrl(), "");
            String filePath = projectRoot + File.separator + uploadPath + relativePath;
            File file = new File(filePath);
            if (file.exists()) {
                return file.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
