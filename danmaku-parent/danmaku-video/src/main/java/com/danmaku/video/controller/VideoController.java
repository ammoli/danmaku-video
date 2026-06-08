package com.danmaku.video.controller;

import com.danmaku.common.dubbo.service.UserDubboService;
import com.danmaku.common.model.dto.UserDTO;
import com.danmaku.common.model.dto.VideoDTO;
import com.danmaku.common.util.RespResult;
import com.danmaku.video.entity.Category;
import com.danmaku.video.entity.Video;
import com.danmaku.video.mapper.CategoryMapper;
import com.danmaku.video.service.VideoService;
import com.danmaku.video.service.VideoStatusDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/video")
public class VideoController {

    @Autowired
    private VideoService videoService;

    @Autowired
    private CategoryMapper categoryMapper;

    @DubboReference(version = "1.0.0", protocol = "dubbo", check = false)
    private UserDubboService userDubboService;

    @GetMapping("/{id}")
    public RespResult<VideoDTO> getVideoById(@PathVariable Long id) {
        videoService.incrementViewCount(id);
        Video video = videoService.getVideoById(id);
        if (video == null) {
            return RespResult.fail("视频不存在");
        }

        VideoDTO dto = new VideoDTO();
        BeanUtils.copyProperties(video, dto);

        // 填充分类名称
        if (video.getCategoryId() != null) {
            Category category = categoryMapper.selectById(video.getCategoryId());
            if (category != null) {
                dto.setCategoryName(category.getName());
            }
        }

        // 填充用户信息
        if (video.getUserId() != null) {
            try {
                UserDTO userDTO = userDubboService.getUserById(video.getUserId());
                if (userDTO != null) {
                    dto.setUsername(userDTO.getUsername());
                    dto.setNickname(userDTO.getNickname());
                    dto.setAvatar(userDTO.getAvatar());
                }
            } catch (Exception e) {
                // 忽略用户服务调用失败
            }
        }

        return RespResult.success(dto);
    }

    @GetMapping("/list")
    public RespResult<List<VideoDTO>> getVideoList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId) {
        List<Video> videos = videoService.getVideoList(page, size, categoryId);
        List<VideoDTO> videoDTOs = new ArrayList<>();
        for (Video video : videos) {
            VideoDTO dto = new VideoDTO();
            BeanUtils.copyProperties(video, dto);

            // 填充分类名称
            if (video.getCategoryId() != null) {
                Category category = categoryMapper.selectById(video.getCategoryId());
                if (category != null) {
                    dto.setCategoryName(category.getName());
                }
            }

            // 填充用户信息
            if (video.getUserId() != null) {
                try {
                    log.info("开始调用Dubbo服务获取用户信息, userId: {}", video.getUserId());
                    UserDTO userDTO = userDubboService.getUserById(video.getUserId());
                    log.info("Dubbo服务返回: {}", userDTO);
                    if (userDTO != null) {
                        dto.setUsername(userDTO.getUsername());
                        dto.setNickname(userDTO.getNickname());
                        dto.setAvatar(userDTO.getAvatar());
                        log.info("成功设置用户信息 - username: {}, nickname: {}, avatar: {}", 
                                userDTO.getUsername(), userDTO.getNickname(), userDTO.getAvatar());
                    } else {
                        log.warn("Dubbo服务返回null - userId: {}", video.getUserId());
                    }
                } catch (Exception e) {
                    log.error("调用Dubbo服务失败 - userId: {}, 错误: {}", video.getUserId(), e.getMessage(), e);
                }
            } else {
                log.warn("视频没有userId - videoId: {}", video.getId());
            }
            videoDTOs.add(dto);
        }
        return RespResult.success(videoDTOs);
    }

    @GetMapping("/search")
    public RespResult<List<VideoDTO>> searchVideos(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<Video> videos = videoService.searchVideos(keyword, page, size);
        List<VideoDTO> videoDTOs = new ArrayList<>();
        for (Video video : videos) {
            VideoDTO dto = new VideoDTO();
            BeanUtils.copyProperties(video, dto);

            // 填充分类名称
            if (video.getCategoryId() != null) {
                Category category = categoryMapper.selectById(video.getCategoryId());
                if (category != null) {
                    dto.setCategoryName(category.getName());
                }
            }

            // 填充用户信息
            if (video.getUserId() != null) {
                try {
                    UserDTO userDTO = userDubboService.getUserById(video.getUserId());
                    if (userDTO != null) {
                        dto.setUsername(userDTO.getUsername());
                        dto.setNickname(userDTO.getNickname());
                        dto.setAvatar(userDTO.getAvatar());
                    }
                } catch (Exception e) {
                    // 忽略用户服务调用失败
                }
            }
            videoDTOs.add(dto);
        }
        return RespResult.success(videoDTOs);
    }

    @PostMapping
    public RespResult<Video> saveVideo(@RequestBody Video video,
                                        @RequestHeader("X-User-Id") Long userId) {
        video.setUserId(userId);
        return RespResult.success(videoService.saveVideo(video));
    }

    @PutMapping("/{id}")
    public RespResult<Video> updateVideo(@PathVariable Long id, @RequestBody Video video,
                                         @RequestHeader("X-User-Id") Long userId,
                                         @RequestHeader(value = "X-Role", required = false) Integer role) {
        return RespResult.success(videoService.updateVideo(id, video, userId, role));
    }

    @DeleteMapping("/{id}")
    public RespResult<Void> deleteVideo(@PathVariable Long id,
                                        @RequestHeader("X-User-Id") Long userId,
                                        @RequestHeader(value = "X-Role", required = false) Integer role) {
        videoService.deleteVideo(id, userId, role);
        return RespResult.success();
    }

    @GetMapping("/categories")
    public RespResult<List<Category>> getCategories() {
        return RespResult.success(categoryMapper.selectList(null));
    }

    @GetMapping("/my")
    public RespResult<List<Video>> getMyVideos(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestHeader("X-User-Id") Long userId) {
        return RespResult.success(videoService.getMyVideos(userId, page, size));
    }

    @GetMapping("/hot")
    public RespResult<List<VideoDTO>> getHotVideos(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId) {
        List<Video> videos = videoService.getHotVideos(page, size, categoryId);
        List<VideoDTO> videoDTOs = new ArrayList<>();
        for (Video video : videos) {
            VideoDTO dto = new VideoDTO();
            BeanUtils.copyProperties(video, dto);

            // 填充分类名称
            if (video.getCategoryId() != null) {
                Category category = categoryMapper.selectById(video.getCategoryId());
                if (category != null) {
                    dto.setCategoryName(category.getName());
                }
            }

            // 填充用户信息
            if (video.getUserId() != null) {
                try {
                    UserDTO userDTO = userDubboService.getUserById(video.getUserId());
                    if (userDTO != null) {
                        dto.setUsername(userDTO.getUsername());
                        dto.setNickname(userDTO.getNickname());
                        dto.setAvatar(userDTO.getAvatar());
                    }
                } catch (Exception e) {
                    // 忽略用户服务调用失败
                }
            }
            videoDTOs.add(dto);
        }
        return RespResult.success(videoDTOs);
    }

    @GetMapping("/my/favorites")
    public RespResult<List<Video>> getMyFavorites(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestHeader("X-User-Id") Long userId) {
        return RespResult.success(videoService.getMyFavorites(userId, page, size));
    }

    @GetMapping("/my/likes")
    public RespResult<List<Video>> getMyLikes(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestHeader("X-User-Id") Long userId) {
        return RespResult.success(videoService.getMyLikes(userId, page, size));
    }

    @PostMapping("/{videoId}/like")
    public RespResult<Void> likeVideo(@PathVariable Long videoId,
                                      @RequestHeader("X-User-Id") Long userId) {
        videoService.likeVideo(videoId, userId);
        return RespResult.success();
    }

    @DeleteMapping("/{videoId}/like")
    public RespResult<Void> unlikeVideo(@PathVariable Long videoId,
                                        @RequestHeader("X-User-Id") Long userId) {
        videoService.unlikeVideo(videoId, userId);
        return RespResult.success();
    }

    @PostMapping("/{videoId}/favorite")
    public RespResult<Void> favoriteVideo(@PathVariable Long videoId,
                                          @RequestHeader("X-User-Id") Long userId) {
        videoService.favoriteVideo(videoId, userId);
        return RespResult.success();
    }

    @DeleteMapping("/{videoId}/favorite")
    public RespResult<Void> unfavoriteVideo(@PathVariable Long videoId,
                                            @RequestHeader("X-User-Id") Long userId) {
        videoService.unfavoriteVideo(videoId, userId);
        return RespResult.success();
    }

    @GetMapping("/user/{userId}")
    public RespResult<List<VideoDTO>> getVideosByUserId(@PathVariable Long userId) {
        List<Video> videos = videoService.getVideosByUserId(userId);
        List<VideoDTO> videoDTOs = new ArrayList<>();
        for (Video video : videos) {
            VideoDTO dto = new VideoDTO();
            BeanUtils.copyProperties(video, dto);
            if (video.getCategoryId() != null) {
                Category category = categoryMapper.selectById(video.getCategoryId());
                if (category != null) {
                    dto.setCategoryName(category.getName());
                }
            }
            if (video.getUserId() != null) {
                try {
                    UserDTO userDTO = userDubboService.getUserById(video.getUserId());
                    if (userDTO != null) {
                        dto.setUsername(userDTO.getUsername());
                        dto.setNickname(userDTO.getNickname());
                        dto.setAvatar(userDTO.getAvatar());
                    }
                } catch (Exception e) {
                }
            }
            videoDTOs.add(dto);
        }
        return RespResult.success(videoDTOs);
    }

    @GetMapping("/{videoId}/status")
    public RespResult<VideoStatusDTO> getVideoStatus(@PathVariable Long videoId,
                                                      @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        VideoStatusDTO status = videoService.getVideoStatus(videoId, userId);
        return RespResult.success(status);
    }
}
