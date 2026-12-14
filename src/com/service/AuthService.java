package com.service;

import com.dao.UserDao;
import com.util.ConflictException;
import com.util.PasswordUtil;
import com.util.TokenUtil;
import com.util.UnauthorizedException;
import com.util.ValidationException;

import java.util.LinkedHashMap;
import java.util.Map;

public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public Map<String, Object> signup(String name, String email, String password, String college) {
        String cleanName = trimOrEmpty(name);
        String cleanEmail = trimOrEmpty(email).toLowerCase();
        String cleanCollege = trimOrEmpty(college);

        if (cleanName.isEmpty()) {
            throw new ValidationException("Name is required.");
        }
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            throw new ValidationException("A valid email address is required.");
        }
        if (password == null || password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters.");
        }
        if (userDao.existsByEmail(cleanEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        String hash = PasswordUtil.hash(password);
        String finalCollege = cleanCollege.isEmpty() ? null : cleanCollege;
        int userId = userDao.createUser(cleanName, cleanEmail, hash, finalCollege);
        String token = TokenUtil.issueToken(userId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("user_id", userId);
        result.put("token", token);
        return result;
    }

    public Map<String, Object> login(String email, String password) {
        String cleanEmail = trimOrEmpty(email).toLowerCase();
        if (cleanEmail.isEmpty() || password == null || password.isEmpty()) {
            throw new ValidationException("Email and password are required.");
        }

        UserDao.AuthRecord auth = userDao.findAuthByEmail(cleanEmail);
        if (auth == null || auth.passwordHash() == null || !PasswordUtil.verify(password, auth.passwordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        String token = TokenUtil.issueToken(auth.userId());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("user_id", auth.userId());
        result.put("token", token);
        return result;
    }

    public void logout(String authHeader) {
        String token = extractBearerToken(authHeader);
        if (token != null) {
            TokenUtil.revokeToken(token);
        }
    }

    public Integer getAuthenticatedUserId(String authHeader) {
        String token = extractBearerToken(authHeader);
        return token == null ? null : TokenUtil.verifyToken(token);
    }

    public int requireAuthenticatedUserId(String authHeader) {
        Integer userId = getAuthenticatedUserId(authHeader);
        if (userId == null) {
            throw new UnauthorizedException("Authentication required. Please log in.");
        }
        return userId;
    }

    private String extractBearerToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7).trim();
        return token.isEmpty() ? null : token;
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
