package com.dao;

import com.util.ApiException;
import com.util.ConflictException;
import com.util.DatabaseException;
import com.util.ValidationException;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public abstract class BaseDao {

    protected Double getNullableDouble(ResultSet rs, String col) throws SQLException {
        BigDecimal bd = rs.getBigDecimal(col);
        return bd == null ? null : bd.doubleValue();
    }

    protected String getTimestampIso(ResultSet rs, String col) throws SQLException {
        Timestamp ts = rs.getTimestamp(col);
        return ts == null ? "" : ts.toInstant().toString();
    }

    protected String getStringOrEmpty(ResultSet rs, String col) throws SQLException {
        String val = rs.getString(col);
        return val == null ? "" : val;
    }

    protected ApiException mapSqlException(String context, SQLException e) {
        String sqlState = e.getSQLState();
        int errorCode = e.getErrorCode();
        if ("45000".equals(sqlState)) {
            return new ValidationException(e.getMessage());
        }
        if (errorCode == 1062) {
            return new ConflictException(duplicateMessage(e.getMessage()));
        }
        if ("23000".equals(sqlState)) {
            return new ConflictException("This record conflicts with existing data.");
        }
        if ("22001".equals(sqlState) || errorCode == 3819) {
            return new ValidationException("One of the values you entered is invalid or too long.");
        }
        return new DatabaseException(context + ": " + e.getMessage(), e);
    }

    private String duplicateMessage(String dbMessage) {
        if (dbMessage != null && dbMessage.contains("uq_one_review_per_user")) {
            return "You have already reviewed this session.";
        }
        if (dbMessage != null && dbMessage.contains("email")) {
            return "An account with this email already exists.";
        }
        return "This record already exists.";
    }
}
