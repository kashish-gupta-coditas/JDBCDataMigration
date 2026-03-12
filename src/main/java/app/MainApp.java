package app;

import config.DBConnection;
import service.MigrationService;

import java.sql.Connection;
import java.util.Scanner;

public class MainApp {

    public static void main(String[] args) {

        try (Connection conn = DBConnection.getConnection();
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to database");

            MigrationService service = new MigrationService();

            // Insert into student_source table(only if not already present)
            service.insertInitialData(conn);

            System.out.println("\nYou can now perform updates or deletions in the student_source table.");
            System.out.println("Press ENTER to migrate data to backup");
            scanner.nextLine(); // Wait for user confirmation

            //Only updated table is copied.
            service.migrate(conn);

            System.out.println("Process completed successfully.");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}