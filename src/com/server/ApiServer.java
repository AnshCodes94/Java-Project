package com.server;

import com.dao.LeaderboardDao;
import com.dao.LearningPlanDao;
import com.dao.MessageDao;
import com.dao.NotificationDao;
import com.dao.RequestDao;
import com.dao.ReviewDao;
import com.dao.SessionDao;
import com.dao.SkillDao;
import com.dao.UserDao;
import com.service.AuthService;
import com.service.LeaderboardService;
import com.service.LearningPlanService;
import com.service.MatchService;
import com.service.MessageService;
import com.service.NotificationService;
import com.service.RequestService;
import com.service.ReviewService;
import com.service.SessionCleanupJob;
import com.service.SessionService;
import com.service.SkillService;
import com.service.UserService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import com.util.ApiException;
import com.util.ForbiddenException;
import com.util.Json;
import com.util.NotFoundException;
import com.util.RequestLogger;
import com.util.ValidationException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;

public class ApiServer {
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws IOException {
        int port = resolvePort();

        UserDao userDao = new UserDao();
        SkillDao skillDao = new SkillDao();
        RequestDao requestDao = new RequestDao();
        SessionDao sessionDao = new SessionDao();
        ReviewDao reviewDao = new ReviewDao();
        LearningPlanDao planDao = new LearningPlanDao();
        MessageDao messageDao = new MessageDao();
        NotificationDao notificationDao = new NotificationDao();
        LeaderboardDao leaderboardDao = new LeaderboardDao();

        AuthService authService = new AuthService(userDao);
        UserService userService = new UserService(userDao, skillDao, requestDao, sessionDao, reviewDao, planDao);
        SkillService skillService = new SkillService(skillDao);
        MatchService matchService = new MatchService(userDao, skillDao);
        RequestService requestService = new RequestService(requestDao);
        SessionService sessionService = new SessionService(sessionDao);
        ReviewService reviewService = new ReviewService(reviewDao);
        LearningPlanService planService = new LearningPlanService(planDao);
        MessageService messageService = new MessageService(messageDao, requestDao, userDao);
        NotificationService notificationService = new NotificationService(notificationDao);
        LeaderboardService leaderboardService = new LeaderboardService(leaderboardDao);

        ApiHandler handler = new ApiHandler(
                authService, userService, skillService, matchService,
                requestService, sessionService, reviewService, planService,
                messageService, notificationService, leaderboardService
        );

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api", handler);
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();
        new SessionCleanupJob(sessionDao).start();

        System.out.println("SkillSync Java API Server running on http://localhost:" + port + "/api");
    }

    private static int resolvePort() {
        String envPort = System.getenv("SKILLSYNC_PORT");
        if (envPort != null && !envPort.isBlank()) {
            try {
                return Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return DEFAULT_PORT;
    }

    private static class ApiHandler implements HttpHandler {
        private final AuthService authService;
        private final UserService userService;
        private final SkillService skillService;
        private final MatchService matchService;
        private final RequestService requestService;
        private final SessionService sessionService;
        private final ReviewService reviewService;
        private final LearningPlanService planService;
        private final MessageService messageService;
        private final NotificationService notificationService;
        private final LeaderboardService leaderboardService;

        ApiHandler(AuthService authService, UserService userService, SkillService skillService,
                   MatchService matchService, RequestService requestService, SessionService sessionService,
                   ReviewService reviewService, LearningPlanService planService, MessageService messageService,
                   NotificationService notificationService, LeaderboardService leaderboardService) {
            this.authService = authService;
            this.userService = userService;
            this.skillService = skillService;
            this.matchService = matchService;
            this.requestService = requestService;
            this.sessionService = sessionService;
            this.reviewService = reviewService;
            this.planService = planService;
            this.messageService = messageService;
            this.notificationService = notificationService;
            this.leaderboardService = leaderboardService;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange);

            String method = exchange.getRequestMethod().toUpperCase();
            if ("OPTIONS".equals(method)) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            try {
                String path = normalizePath(exchange.getRequestURI().getPath());
                Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
                Map<String, Object> body = readJsonBody(exchange, method);
                String authHeader = exchange.getRequestHeaders().getFirst("Authorization");

                ApiResponse response = route(method, path, query, body, authHeader);
                sendJson(exchange, response.status(), response.body());
            } catch (ApiException e) {
                sendJson(exchange, e.getStatusCode(), Map.of("error", e.getMessage()));
            } catch (NumberFormatException e) {
                sendJson(exchange, 400, Map.of("error", "Invalid numeric identifier."));
            } catch (Exception e) {
                sendJson(exchange, 500, Map.of("error", "Internal server error: " + e.getMessage()));
            }
        }

        private ApiResponse route(String method, String path, Map<String, String> query,
                                  Map<String, Object> body, String authHeader) {
            if ("GET".equals(method) && "/api/health".equals(path)) {
                return ApiResponse.ok(Map.of("status", "ok"));
            }

            if ("GET".equals(method) && "/api/me".equals(path)) {
                Integer userId = authService.getAuthenticatedUserId(authHeader);
                Map<String, Object> res = new LinkedHashMap<>();
                res.put("user_id", userId);
                return ApiResponse.ok(res);
            }

            if ("POST".equals(method) && "/api/signup".equals(path)) {
                return ApiResponse.created(authService.signup(
                        str(body, "name"), str(body, "email"), str(body, "password"), str(body, "college")
                ));
            }

            if ("POST".equals(method) && "/api/login".equals(path)) {
                return ApiResponse.ok(authService.login(str(body, "email"), str(body, "password")));
            }

            if ("POST".equals(method) && "/api/logout".equals(path)) {
                authService.logout(authHeader);
                return ApiResponse.ok(Map.of("ok", true));
            }

            if ("GET".equals(method) && "/api/db".equals(path)) {
                Integer userId = authService.getAuthenticatedUserId(authHeader);
                return ApiResponse.ok(userService.getDatabaseSnapshot(userId));
            }

            if ("GET".equals(method) && "/api/users".equals(path)) {
                return ApiResponse.ok(userService.getPublicProfiles());
            }

            if ("GET".equals(method) && path.startsWith("/api/users/") && path.endsWith("/skills")) {
                int targetId = parseMiddleId(path, "/api/users/", "/skills");
                return ApiResponse.ok(skillService.getUserSkills(targetId));
            }

            if ("GET".equals(method) && path.startsWith("/api/users/") && path.endsWith("/reviews")) {
                int targetId = parseMiddleId(path, "/api/users/", "/reviews");
                return ApiResponse.ok(reviewService.getUserReviews(targetId));
            }

            if ("GET".equals(method) && path.startsWith("/api/users/")) {
                int targetId = parseTailId(path, "/api/users/");
                Integer me = authService.getAuthenticatedUserId(authHeader);
                return ApiResponse.ok(userService.getUserProfile(targetId, me != null && me == targetId));
            }

            if ("PUT".equals(method) && "/api/users/me".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                return ApiResponse.ok(userService.updateProfile(
                        userId, str(body, "name"), str(body, "bio"), str(body, "college"),
                        str(body, "level", "skill_level"), str(body, "availability")
                ));
            }

            if ("PUT".equals(method) && path.startsWith("/api/users/")) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int targetId = parseTailId(path, "/api/users/");
                if (userId != targetId) {
                    throw new ForbiddenException("You can only update your own profile.");
                }
                return ApiResponse.ok(userService.updateProfile(
                        userId, str(body, "name"), str(body, "bio"), str(body, "college"),
                        str(body, "level", "skill_level"), str(body, "availability")
                ));
            }

            if ("GET".equals(method) && "/api/skills".equals(path)) {
                return ApiResponse.ok(skillService.getAllSkills());
            }

            if ("POST".equals(method) && ("/api/skills".equals(path) || "/api/users/me/skills".equals(path))) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                skillService.addSkill(userId, str(body, "name"), str(body, "type"));
                return ApiResponse.created(Map.of("ok", true));
            }

            if ("DELETE".equals(method) && path.startsWith("/api/user-skills/")) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int userSkillId = parseTailId(path, "/api/user-skills/");
                skillService.removeSkill(userId, userSkillId);
                return ApiResponse.ok(Map.of("ok", true));
            }

            if ("GET".equals(method) && "/api/matches".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                boolean mutualOnly = "true".equalsIgnoreCase(query.get("mutualOnly"));
                return ApiResponse.ok(matchService.findMatches(
                        userId, query.get("skill"), query.get("college"),
                        query.get("level"), query.get("availability"), mutualOnly
                ));
            }

            if ("GET".equals(method) && "/api/requests".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                return ApiResponse.ok(requestService.getRequests(userId, query.get("type")));
            }

            if ("POST".equals(method) && "/api/requests".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                requestService.sendRequest(userId, integer(body, "receiver_id"));
                return ApiResponse.created(Map.of("ok", true));
            }

            if ("PUT".equals(method) && path.startsWith("/api/requests/")) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int requestId = parseTailId(path, "/api/requests/");
                boolean accept = Boolean.TRUE.equals(body.get("accept"));
                requestService.respondRequest(userId, requestId, accept);
                return ApiResponse.ok(Map.of("ok", true));
            }

            if ("DELETE".equals(method) && path.startsWith("/api/requests/")) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int requestId = parseTailId(path, "/api/requests/");
                requestService.cancelRequest(userId, requestId);
                return ApiResponse.ok(Map.of("ok", true));
            }

            if ("GET".equals(method) && "/api/sessions".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                return ApiResponse.ok(sessionService.getSessions(userId, query.get("status")));
            }

            if ("GET".equals(method) && path.startsWith("/api/sessions/") && path.endsWith("/reviews")) {
                int sessionId = parseMiddleId(path, "/api/sessions/", "/reviews");
                return ApiResponse.ok(reviewService.getSessionReviews(sessionId));
            }

            if ("GET".equals(method) && path.startsWith("/api/sessions/")) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int sessionId = parseTailId(path, "/api/sessions/");
                return ApiResponse.ok(sessionService.getSession(userId, sessionId));
            }

            if ("POST".equals(method) && "/api/sessions".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                sessionService.scheduleSession(
                        userId, integer(body, "request_id"), integer(body, "skill_id"), str(body, "scheduled_at")
                );
                return ApiResponse.created(Map.of("ok", true));
            }

            if ("PUT".equals(method) && path.startsWith("/api/sessions/") && path.endsWith("/complete")) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int sessionId = parseMiddleId(path, "/api/sessions/", "/complete");
                sessionService.completeSession(userId, sessionId);
                return ApiResponse.ok(Map.of("ok", true));
            }

            if ("PUT".equals(method) && path.startsWith("/api/sessions/") && path.endsWith("/cancel")) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int sessionId = parseMiddleId(path, "/api/sessions/", "/cancel");
                sessionService.cancelSession(userId, sessionId);
                return ApiResponse.ok(Map.of("ok", true));
            }

            if ("POST".equals(method) && "/api/reviews".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                reviewService.submitReview(
                        userId, integer(body, "session_id"), integer(body, "reviewee_id"),
                        integer(body, "rating"), str(body, "text", "review_text")
                );
                return ApiResponse.created(Map.of("ok", true));
            }

            if ("GET".equals(method) && "/api/learning-plans".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                return ApiResponse.ok(planService.getPlansWithProgress(userId));
            }

            if ("POST".equals(method) && "/api/learning-plans".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int planId = planService.createPlan(userId, str(body, "title"));
                return ApiResponse.created(Map.of("plan_id", planId));
            }

            if ("POST".equals(method) && "/api/milestones".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                planService.addMilestone(userId, str(body, "text"));
                return ApiResponse.created(Map.of("ok", true));
            }

            if ("PUT".equals(method) && path.startsWith("/api/milestones/") && path.endsWith("/toggle")) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int milestoneId = parseMiddleId(path, "/api/milestones/", "/toggle");
                planService.toggleMilestone(userId, milestoneId);
                return ApiResponse.ok(Map.of("ok", true));
            }

            if ("DELETE".equals(method) && path.startsWith("/api/milestones/")) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                int milestoneId = parseTailId(path, "/api/milestones/");
                planService.removeMilestone(userId, milestoneId);
                return ApiResponse.ok(Map.of("ok", true));
            }

            if ("GET".equals(method) && "/api/conversations".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                return ApiResponse.ok(messageService.getConversations(userId));
            }

            if ("GET".equals(method) && "/api/messages".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                String partnerParam = query.get("partnerId");
                if (partnerParam == null || partnerParam.isBlank()) {
                    throw new ValidationException("partnerId query parameter is required.");
                }
                return ApiResponse.ok(messageService.getMessages(userId, Integer.parseInt(partnerParam)));
            }

            if ("POST".equals(method) && "/api/messages".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                messageService.sendMessage(userId, integer(body, "receiver_id"), str(body, "body"));
                return ApiResponse.created(Map.of("ok", true));
            }

            if ("GET".equals(method) && "/api/notifications".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                boolean unreadOnly = "true".equalsIgnoreCase(query.get("unreadOnly"));
                return ApiResponse.ok(notificationService.getNotifications(userId, unreadOnly));
            }

            if ("PUT".equals(method) && "/api/notifications/read".equals(path)) {
                int userId = authService.requireAuthenticatedUserId(authHeader);
                notificationService.markAllRead(userId);
                return ApiResponse.ok(Map.of("ok", true));
            }

            if ("GET".equals(method) && "/api/leaderboard".equals(path)) {
                return ApiResponse.ok(leaderboardService.getLeaderboard());
            }

            throw new NotFoundException("API endpoint not found: " + method + " " + path);
        }

        private void addCorsHeaders(HttpExchange exchange) {
            String origin = System.getenv("SKILLSYNC_CORS_ORIGIN");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin",
                    (origin == null || origin.isBlank()) ? "*" : origin);
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        }

        private String normalizePath(String path) {
            if (path.endsWith("/") && path.length() > 4) {
                return path.substring(0, path.length() - 1);
            }
            return path;
        }

        private Map<String, Object> readJsonBody(HttpExchange exchange, String method) throws IOException {
            if ("GET".equals(method) || "DELETE".equals(method)) {
                return Map.of();
            }
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
            String raw = sb.toString().trim();
            return raw.isEmpty() ? Map.of() : Json.parseObject(raw);
        }

        private Map<String, String> parseQuery(String rawQuery) {
            Map<String, String> params = new LinkedHashMap<>();
            if (rawQuery == null || rawQuery.isBlank()) {
                return params;
            }
            for (String pair : rawQuery.split("&")) {
                int idx = pair.indexOf('=');
                if (idx > 0) {
                    String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                    String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                    params.put(k, v);
                }
            }
            return params;
        }

        private void sendJson(HttpExchange exchange, int status, Object data) throws IOException {
            RequestLogger.log(exchange.getRequestMethod(), exchange.getRequestURI().getPath(), status);
            byte[] bytes = Json.stringify(data).getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        }

        private String str(Map<String, Object> body, String... keys) {
            for (String key : keys) {
                Object val = body.get(key);
                if (val != null) {
                    return val.toString();
                }
            }
            return "";
        }

        private int integer(Map<String, Object> body, String key) {
            Object val = body.get(key);
            if (val instanceof Number n) {
                return n.intValue();
            }
            if (val != null && !val.toString().isBlank()) {
                return Integer.parseInt(val.toString().trim());
            }
            return 0;
        }

        private int parseTailId(String path, String prefix) {
            return Integer.parseInt(path.substring(prefix.length()));
        }

        private int parseMiddleId(String path, String prefix, String suffix) {
            return Integer.parseInt(path.substring(prefix.length(), path.length() - suffix.length()));
        }
    }

    private record ApiResponse(int status, Object body) {
        static ApiResponse ok(Object body) {
            return new ApiResponse(200, body);
        }

        static ApiResponse created(Object body) {
            return new ApiResponse(201, body);
        }
    }
}
