package com.danmaku.user.service;

import com.danmaku.common.model.dto.ConversationDTO;
import com.danmaku.common.model.dto.PrivateMessageDTO;
import com.danmaku.common.model.request.SendMessageRequest;

import java.util.List;

public interface PrivateMessageService {

    void sendMessage(Long senderId, SendMessageRequest request);

    List<ConversationDTO> getConversationList(Long userId, Integer page, Integer size);

    List<PrivateMessageDTO> getConversationDetail(Long userId, Long otherUserId, Integer page, Integer size);

    void markAsRead(Long userId, Long otherUserId);

    void deleteConversation(Long userId, Long otherUserId);

    Long getUnreadCount(Long userId);
}
