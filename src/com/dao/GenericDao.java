package com.dao;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;

public class GenericDao {
    Connection connection;

    public GenericDao(Connection connection) {
        this.connection = connection;
    }

    public void showTable(String tableName) {
        String query = "select * from " + tableName;
        try {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(query);
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();

            // loop 1: rows padho aur har column ki sabse lambi value naapo
            List<String[]> rows = new ArrayList<>();
            int[] width = new int[columnCount];
            for (int i = 0; i < columnCount; i++) {
                width[i] = metaData.getColumnName(i + 1).length();
            }
            while (resultSet.next()) {
                String[] row = new String[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    row[i] = resultSet.getString(i + 1);
                    if (row[i] == null) {
                        row[i] = "NULL";
                    }
                    width[i] = Math.max(width[i], row[i].length());
                }
                rows.add(row);
            }

            // loop 2: header print (har column apni width + 2 space mein)
            for (int i = 0; i < columnCount; i++) {
                System.out.printf("%-" + (width[i] + 2) + "s", metaData.getColumnName(i + 1));
            }
            System.out.println();

            // loop 3: har row print, same width se
            for (String[] row : rows) {
                for (int i = 0; i < columnCount; i++) {
                    System.out.printf("%-" + (width[i] + 2) + "s", row[i]);
                }
                System.out.println();
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void performTransaction(List<String> sqlCommands) throws SQLException {
        try {
            connection.setAutoCommit(false);

            for (String sql : sqlCommands) {
                Statement st = connection.createStatement();
                st.executeUpdate(sql);
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
        } finally {
            connection.setAutoCommit(true);
        }
    }
}