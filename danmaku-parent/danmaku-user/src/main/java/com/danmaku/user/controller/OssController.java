package com.danmaku.user.controller;

import com.danmaku.common.util.RespResult;
import com.danmaku.user.util.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/oss")
public class OssController {

    @Autowired
    private FileUtil fileUtil;

    @PostMapping("/upload/avatar")
    public RespResult<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileUtil.uploadAvatar(file);
            return RespResult.success(url);
        } catch (Exception e) {
            return RespResult.fail("头像上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/upload/cover")
    public RespResult<String> uploadCover(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileUtil.uploadCover(file);
            return RespResult.success(url);
        } catch (Exception e) {
            return RespResult.fail("封面上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/upload/video")
    public RespResult<String> uploadVideo(@RequestParam("file") MultipartFile file) {
        try {
            String url = fileUtil.uploadVideo(file);
            return RespResult.success(url);
        } catch (Exception e) {
            return RespResult.fail("视频上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/upload/file")
    public RespResult<String> uploadFile(@RequestParam("file") MultipartFile file,
                                         @RequestParam(value = "type", defaultValue = "other") String type) {
        try {
            String url;
            switch (type) {
                case "avatar":
                    url = fileUtil.uploadAvatar(file);
                    break;
                case "cover":
                    url = fileUtil.uploadCover(file);
                    break;
                case "video":
                    url = fileUtil.uploadVideo(file);
                    break;
                default:
                    url = fileUtil.uploadFile(file, "other");
            }
            return RespResult.success(url);
        } catch (Exception e) {
            return RespResult.fail("文件上传失败: " + e.getMessage());
        }
    }
}
