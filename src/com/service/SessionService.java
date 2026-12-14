package com.service;

import com.dao.SessionDao;
import com.model.Session;
import com.util.ForbiddenException;
import com.util.NotFoundException;
import com.util.ValidationException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class SessionService {
    private static final DateTimeFormatter MYSQL_DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SessionDao sessionDao;

    public SessionService(SessionDao sessionDao) {
        this.sessionDao = sessionDao;
    }

    public List<Map<String, Object>> getSessions(int userId, String statusFilter) {
        return sessionDao.findSessionsForUser(userId).stream()
                .filter(s -> statusFilter == null || statusFilter.isBlank()
                        || s.getStatus().equalsIgnoreCase(statusFilter.trim()))
                .map(Session::toMap)
                .toList();
    }

    public Map<String, Object> getSession(int userId, int sessionId) {
        Session session = sessionDao.findById(sessionId);
        if (session == null) {
            throw new NotFoundException("Session not found.");
        }
        if (session.getRequesterId() != userId && session.getReceiverId() != userId) {
            throw new ForbiddenException("You do not have access to this session.");
        }
        return session.toMap();
    }

    public void scheduleSession(int userId, int requestId, int skillId, String scheduledAt) {
        if (requestId <= 0 || skillId <= 0) {
            throw new ValidationException("Valid request_id and skill_id are required.");
        }
        if (scheduledAt == null || scheduledAt.isBlank()) {
            throw new ValidationException("scheduled_at is required.");
        }
        sessionDao.scheduleSession(userId, requestId, skillId, toMysqlDateTime(scheduledAt));
    }

    public static String toMysqlDateTime(String value) {
        try {
            return LocalDateTime.parse(value.trim().replace(' ', 'T')).format(MYSQL_DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Please enter a valid date and time for the session.");
        }
    }

    public void completeSession(int userId, int sessionId) {
        Session session = sessionDao.findById(sessionId);
        if (session == null) {
            throw new NotFoundException("Session not found.");
        }
        if (session.getRequesterId() != userId && session.getReceiverId() != userId) {
            throw new ForbiddenException("Only session participants can complete a session.");
        }
        sessionDao.completeSession(userId, sessionId);
    }

    public void cancelSession(int userId, int sessionId) {
        Session session = sessionDao.findById(sessionId);
        if (session == null) {
            throw new NotFoundException("Session not found.");
        }
        if (session.getRequesterId() != userId && session.getReceiverId() != userId) {
            throw new ForbiddenException("Only session participants can cancel a session.");
        }
        sessionDao.cancelSession(userId, sessionId);
    }
}
