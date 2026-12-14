package com.service;

import com.dao.RequestDao;
import com.model.ConnectionRequest;
import com.util.ForbiddenException;
import com.util.NotFoundException;
import com.util.ValidationException;

import java.util.List;
import java.util.Map;

public class RequestService {
    private final RequestDao requestDao;

    public RequestService(RequestDao requestDao) {
        this.requestDao = requestDao;
    }

    public List<Map<String, Object>> getRequests(int userId, String type) {
        List<ConnectionRequest> all = requestDao.findRequestsForUser(userId);
        return all.stream()
                .filter(r -> switch (type == null ? "all" : type.toLowerCase()) {
                    case "received" -> "pending".equals(r.getStatus()) && r.getReceiverId() == userId;
                    case "sent" -> "pending".equals(r.getStatus()) && r.getRequesterId() == userId;
                    case "accepted" -> "accepted".equals(r.getStatus());
                    default -> true;
                })
                .map(ConnectionRequest::toMap)
                .toList();
    }

    public void sendRequest(int requesterId, int receiverId) {
        if (receiverId <= 0) {
            throw new ValidationException("Valid receiver_id is required.");
        }
        if (requesterId == receiverId) {
            throw new ValidationException("A user cannot send a request to themselves.");
        }
        requestDao.sendRequest(requesterId, receiverId);
    }

    public void respondRequest(int userId, int requestId, boolean accept) {
        ConnectionRequest req = requestDao.findById(requestId);
        if (req == null) {
            throw new NotFoundException("Connection request not found.");
        }
        if (req.getReceiverId() != userId) {
            throw new ForbiddenException("Only the receiver can accept or reject this request.");
        }
        requestDao.respondRequest(userId, requestId, accept);
    }

    public void cancelRequest(int userId, int requestId) {
        ConnectionRequest req = requestDao.findById(requestId);
        if (req == null) {
            throw new NotFoundException("Connection request not found.");
        }
        if (req.getRequesterId() != userId) {
            throw new ForbiddenException("Only your own pending requests can be cancelled.");
        }
        requestDao.cancelRequest(userId, requestId);
    }
}
