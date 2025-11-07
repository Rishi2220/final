package com.social.network.message.service;

import com.social.network.entity.User;
import com.social.network.message.entity.Message;
import com.social.network.message.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;

    public MessageServiceImpl(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Override
    public Message sendMessage(User sender, User receiver, String content) {
        Message message = new Message(sender, receiver, content, "sent");
        return messageRepository.save(message);
    }

    @Override
    public List<Message> getConversation(User user1, User user2) {
        List<Message> conversation1 = messageRepository.findBySenderAndReceiverOrderByTimestampAsc(user1, user2);
        List<Message> conversation2 = messageRepository.findBySenderAndReceiverOrderByTimestampAsc(user2, user1);
        conversation1.addAll(conversation2);
        conversation1.sort((m1, m2) -> m1.getTimestamp().compareTo(m2.getTimestamp()));
        return conversation1;
    }

    @Override
    public List<Message> getReceivedMessages(User receiver) {
        return messageRepository.findByReceiver(receiver);
    }
}
