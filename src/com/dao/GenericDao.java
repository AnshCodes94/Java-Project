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

            for (int i = 1; i <= columnCount; i++) {
                System.out.printf("%-20s", metaData.getColumnName(i));
            }
            System.out.println();

            while (resultSet.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    String data = resultSet.getString(i);
                    if (data == null) {
                        data = "NULL";
                    }
                    // lambi value cut karke .. lagate hain taaki columns seedhe rahein
                    if (data.length() > 18) {
                        data = data.substring(0, 17) + "..";
                    }
                    System.out.printf("%-20s", data);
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