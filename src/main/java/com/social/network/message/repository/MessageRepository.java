package com.social.network.message.repository;

import com.social.network.message.entity.Message;
import com.social.network.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    // Fetch messages between two users (sender → receiver)
    List<Message> findBySenderAndReceiverOrderByTimestampAsc(User sender, User receiver);

    // Fetch messages in the opposite direction (receiver → sender)
    List<Message> findByReceiverAndSenderOrderByTimestampAsc(User receiver, User sender);

    // Fetch all messages sent or received by a user
    List<Message> findBySenderOrReceiver(User sender, User receiver);

    List<Message> findByReceiver(User receiver);
}


