package com.test;

import com.model.UserSkill;
import com.service.MatchService;
import com.service.SessionService;
import com.util.Json;
import com.util.PasswordUtil;
import com.util.TokenUtil;
import com.util.ValidationException;

import java.util.List;
import java.util.Map;

public class BackendUnitTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testPasswordHashing();
        testTokenIssueAndRevoke();
        testJsonRoundTrip();
        testMatchScoring();
        testSessionDateConversion();

        System.out.println("Tests passed: " + passed + ", failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testPasswordHashing() {
        String hash = PasswordUtil.hash("secret123");
        assertTrue(hash.contains(":"), "Password hash should contain salt separator");
        assertTrue(PasswordUtil.verify("secret123", hash), "Correct password should verify");
        assertTrue(!PasswordUtil.verify("wrong", hash), "Wrong password should not verify");
    }

    private static void testTokenIssueAndRevoke() {
        String token = TokenUtil.issueToken(42);
        assertEquals(42, TokenUtil.verifyToken(token), "Valid token should return userId 42");
        assertEquals(null, TokenUtil.verifyToken(token + "tamper"), "Tampered token must fail");
        TokenUtil.revokeToken(token);
        assertEquals(null, TokenUtil.verifyToken(token), "Revoked token must fail");
    }

    private static void testJsonRoundTrip() {
        Map<String, Object> parsed = Json.parseObject("{\"name\":\"Aarav\",\"rating\":4.5,\"active\":true}");
        assertEquals("Aarav", parsed.get("name"), "JSON string parse");
        assertEquals(4.5, parsed.get("rating"), "JSON double parse");
        assertEquals(true, parsed.get("active"), "JSON boolean parse");

        String serialized = Json.stringify(Map.of("ok", true, "msg", "hi\n\"there\""));
        assertTrue(serialized.contains("\\n\\\"there\\\""), "JSON string escaping");
    }

    private static void testMatchScoring() {
        List<UserSkill> me = List.of(
                new UserSkill(1, 1, 1, "teach", "HTML"),
                new UserSkill(2, 1, 4, "learn", "SQL")
        );
        List<UserSkill> them = List.of(
                new UserSkill(3, 2, 4, "teach", "SQL"),
                new UserSkill(4, 2, 1, "learn", "HTML")
        );
        Map<String, Object> match = MatchService.computeMatch(me, them);
        assertEquals(true, match.get("perfect"), "Mutual match should be marked perfect");
        assertEquals(99, match.get("score"), "Full mutual match should score 99");
    }

    private static void testSessionDateConversion() {
        assertEquals("2027-01-05 10:30:00", SessionService.toMysqlDateTime("2027-01-05T10:30"), "Browser date-time converts to MySQL format");
        assertEquals("2027-01-05 10:30:15", SessionService.toMysqlDateTime("2027-01-05 10:30:15"), "Date-time with seconds is accepted");
        boolean rejected = false;
        try {
            SessionService.toMysqlDateTime("garbage");
        } catch (ValidationException e) {
            rejected = true;
        }
        assertTrue(rejected, "Invalid date-time must be rejected");
    }

    private static void assertTrue(boolean cond, String label) {
        if (cond) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL: " + label);
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        boolean eq = expected == null ? actual == null : expected.equals(actual);
        if (eq) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL: " + label + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }
}
