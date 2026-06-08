package com.danmaku.user.service;

import com.danmaku.user.entity.Conversation;

import java.util.List;

public interface ConversationService {

    void createOrUpdateConversation(Long userId1, Long userId2, String lastMessage);

    Conversation getConversationByUsers(Long userId1, Long userId2);

    List<Conversation> getUserConversations(Long userId);

    void deleteConversation(Long userId1, Long userId2);
}
