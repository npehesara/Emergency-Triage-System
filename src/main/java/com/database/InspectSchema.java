package com.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;

public class InspectSchema {
    public static void main(String[] args) {
        System.out.println("Inspecting Doctor and Treatment tables...");
        try (Connection conn = DatabaseConnection.getConnection()) {
            inspectTable(conn, "Doctor");
            inspectTable(conn, "Treatment");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void inspectTable(Connection conn, String tableName) {
        System.out.println("\nColumns for table: " + tableName);
        String sql = "SELECT TOP 1 * FROM [" + tableName + "]";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int count = meta.getColumnCount();
            for (int i = 1; i <= count; i++) {
                System.out.println(" - " + meta.getColumnName(i) + " (" + meta.getColumnTypeName(i) + ")");
            }
        } catch (Exception e) {
            System.out.println("Error inspecting " + tableName + ": " + e.getMessage());
        }
    }
}
