package com.service;

import com.dao.SessionDao;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SessionCleanupJob {
    private final SessionDao sessionDao;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "session-cleanup");
        thread.setDaemon(true);
        return thread;
    });

    public SessionCleanupJob(SessionDao sessionDao) {
        this.sessionDao = sessionDao;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::runOnce, 0, 1, TimeUnit.HOURS);
    }

    private void runOnce() {
        try {
            int cancelled = sessionDao.cancelMissedSessions();
            if (cancelled > 0) {
                System.out.println("Cleanup: cancelled " + cancelled + " missed session(s).");
            }
        } catch (RuntimeException e) {
            System.out.println("Cleanup failed: " + e.getMessage());
        }
    }
}
