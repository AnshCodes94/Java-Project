package com.dao;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.*;

public class ShowTablesDao {
    Connection connection;

    public ShowTablesDao(Connection connection) {
        this.connection = connection;
    }

    public void showTable(String tableName) {
        String query = "select * from " + tableName;
        try {
            // pehli baar query: har column ki sabse lambi value ki width naapo
            ResultSet resultSet = connection.createStatement().executeQuery(query);
            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();
            int[] width = new int[columnCount];
            for (int i = 0; i < columnCount; i++) {
                width[i] = metaData.getColumnName(i + 1).length();
            }
            while (resultSet.next()) {
                for (int i = 0; i < columnCount; i++) {
                    String value = resultSet.getString(i + 1);
                    if (value == null) {
                        value = "NULL";
                    }
                    width[i] = Math.max(width[i], value.length());
                }
            }

            // doosri baar query: header aur rows ko un widths mein print karo
            resultSet = connection.createStatement().executeQuery(query);
            for (int i = 0; i < columnCount; i++) {
                System.out.printf("%-" + (width[i] + 2) + "s", metaData.getColumnName(i + 1));
            }
            System.out.println();
            while (resultSet.next()) {
                for (int i = 0; i < columnCount; i++) {
                    String value = resultSet.getString(i + 1);
                    if (value == null) {
                        value = "NULL";
                    }
                    System.out.printf("%-" + (width[i] + 2) + "s", value);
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