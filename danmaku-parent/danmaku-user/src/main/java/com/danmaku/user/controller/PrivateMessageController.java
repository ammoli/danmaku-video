package com.danmaku.user.controller;

import com.danmaku.common.model.dto.ConversationDTO;
import com.danmaku.common.model.dto.PrivateMessageDTO;
import com.danmaku.common.model.request.SendMessageRequest;
import com.danmaku.common.util.RespResult;
import com.danmaku.user.service.PrivateMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message")
public class PrivateMessageController {

    @Autowired
    private PrivateMessageService privateMessageService;

    @PostMapping("/send")
    public RespResult<Void> sendMessage(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody SendMessageRequest request) {
        privateMessageService.sendMessage(userId, request);
        return RespResult.success();
    }

    @GetMapping("/conversations")
    public RespResult<List<ConversationDTO>> getConversationList(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        List<ConversationDTO> list = privateMessageService.getConversationList(userId, page, size);
        return RespResult.success(list);
    }

    @GetMapping("/conversation/{otherUserId}")
    public RespResult<List<PrivateMessageDTO>> getConversationDetail(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long otherUserId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        List<PrivateMessageDTO> list = privateMessageService.getConversationDetail(userId, otherUserId, page, size);
        return RespResult.success(list);
    }

    @PutMapping("/conversation/{otherUserId}/read")
    public RespResult<Void> markAsRead(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long otherUserId) {
        privateMessageService.markAsRead(userId, otherUserId);
        return RespResult.success();
    }

    @DeleteMapping("/conversation/{otherUserId}")
    public RespResult<Void> deleteConversation(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long otherUserId) {
        privateMessageService.deleteConversation(userId, otherUserId);
        return RespResult.success();
    }

    @GetMapping("/unread-count")
    public RespResult<Long> getUnreadCount(@RequestHeader("X-User-Id") Long userId) {
        Long count = privateMessageService.getUnreadCount(userId);
        return RespResult.success(count);
    }
}
