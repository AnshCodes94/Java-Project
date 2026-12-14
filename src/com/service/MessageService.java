package com.service;

import com.dao.MessageDao;
import com.dao.RequestDao;
import com.dao.UserDao;
import com.model.ConnectionRequest;
import com.model.Message;
import com.model.User;
import com.util.ForbiddenException;
import com.util.ValidationException;

import java.util.List;
import java.util.Map;

public class MessageService {
    private final MessageDao messageDao;
    private final RequestDao requestDao;
    private final UserDao userDao;

    public MessageService(MessageDao messageDao, RequestDao requestDao, UserDao userDao) {
        this.messageDao = messageDao;
        this.requestDao = requestDao;
        this.userDao = userDao;
    }

    public List<Map<String, Object>> getConversations(int userId) {
        List<ConnectionRequest> accepted = requestDao.findRequestsForUser(userId).stream()
                .filter(r -> "accepted".equals(r.getStatus()))
                .toList();

        return accepted.stream()
                .map(r -> r.getRequesterId() == userId ? r.getReceiverId() : r.getRequesterId())
                .distinct()
                .map(partnerId -> userDao.findProfileById(partnerId, false))
                .filter(u -> u != null)
                .map((User u) -> u.toMap(false))
                .toList();
    }

    public List<Map<String, Object>> getMessages(int userId, int partnerId) {
        if (partnerId <= 0) {
            throw new ValidationException("Valid partner_id is required.");
        }
        if (!isConnected(userId, partnerId)) {
            throw new ForbiddenException("You can only view messages with accepted connections.");
        }
        return messageDao.findMessagesBetween(userId, partnerId).stream()
                .map(Message::toMap)
                .toList();
    }

    public void sendMessage(int senderId, int receiverId, String body) {
        if (receiverId <= 0) {
            throw new ValidationException("Valid receiver_id is required.");
        }
        if (senderId == receiverId) {
            throw new ValidationException("You cannot message yourself.");
        }
        String cleanBody = body == null ? "" : body.trim();
        if (cleanBody.isEmpty()) {
            throw new ValidationException("Message body cannot be empty.");
        }
        messageDao.sendMessage(senderId, receiverId, cleanBody);
    }

    private boolean isConnected(int userId, int partnerId) {
        return requestDao.findRequestsForUser(userId).stream()
                .anyMatch(r -> "accepted".equals(r.getStatus())
                        && ((r.getRequesterId() == userId && r.getReceiverId() == partnerId)
                        || (r.getRequesterId() == partnerId && r.getReceiverId() == userId)));
    }
}
