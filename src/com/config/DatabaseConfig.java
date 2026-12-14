package com.config;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/SkillSync"
            + "?useSSL=false&allowPublicKeyRetrieval=true"
            + "&connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true";
    private static final MysqlDataSource DATA_SOURCE = createDataSource();

    private DatabaseConfig() {
    }

    private static MysqlDataSource createDataSource() {
        MysqlDataSource ds = new MysqlDataSource();
        ds.setUrl(readSetting("SKILLSYNC_DB_URL", DEFAULT_URL));
        ds.setUser(readSetting("SKILLSYNC_DB_USER", "skillsync"));
        ds.setPassword(readSetting("SKILLSYNC_DB_PASSWORD", "skillsync123"));
        return ds;
    }

    private static String readSetting(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value;
    }

    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }
}
