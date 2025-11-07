package com.social.network.message.service;

import com.social.network.entity.User;
import com.social.network.message.entity.Message;
import java.util.List;

public interface MessageService {

    Message sendMessage(User sender, User receiver, String content);

    List<Message> getConversation(User sender, User receiver);

    List<Message> getReceivedMessages(User receiver);
}

