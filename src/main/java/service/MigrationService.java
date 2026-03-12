package service;

import dao.StudentDAO;

import java.sql.Connection;
import java.util.Scanner;

public class MigrationService {

    private final StudentDAO studentDAO = new StudentDAO();

    // Called ONLY to insert initial data
    public void insertInitialData(Connection conn) {
        try {
            // Ensure tables exist
            studentDAO.createTables(conn);

            // Insert 10,000 records (skips if already exist)
            studentDAO.insertStudents(conn, 10000);

        } catch (Exception e) {
            System.out.println("Error inserting initial data: " + e.getMessage());
        }
    }

    // Migration: only sync backup with source, no inserts
    public void migrate(Connection conn) {
        try {
            conn.setAutoCommit(false);   // Start transaction

            studentDAO.fullSyncToBackup(conn);

            conn.commit();
            System.out.println("Migration completed successfully.");

        } catch (Exception e) {
            try { conn.rollback(); } catch (Exception ex) { /* ignore */ }
            System.out.println("Error occurred: " + e.getMessage());
        }
    }
}