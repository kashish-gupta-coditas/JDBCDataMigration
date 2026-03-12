package dao;
import model.Student;

import java.sql.*;
import java.util.Random;


public class StudentDAO {

    private static Random random = new Random();

    public void createTables(Connection conn) throws SQLException {

        String sourceTable = """
                CREATE TABLE IF NOT EXISTS student_source (
                    studentId INT PRIMARY KEY,
                    name VARCHAR(100),
                    age INT,
                    city varchar(50)
                )
                """;

        String backupTable = """
                CREATE TABLE IF NOT EXISTS student_backup (
                    studentId INT PRIMARY KEY,
                    name VARCHAR(100),
                    age INT,
                    city varchar(50)
                )
                """;

        Statement stmt = conn.createStatement();
        stmt.executeUpdate(sourceTable);
        stmt.executeUpdate(backupTable);
    }

    public static String randomCity(){
        String cities[] = {"Mumbai","Pune","Varanasi","Nashik","Nagpur","Delhi"};
        return cities[random.nextInt(cities.length)];
    }

    public int countStudents(Connection conn) throws SQLException {

        String sql = "SELECT COUNT(*) FROM student_source";

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        if (rs.next()) {
            return rs.getInt(1);
        }

        return 0;
    }

    public void insertStudents(Connection conn, int count) throws SQLException {

        int existingRecords = countStudents(conn);

        if (existingRecords >= count) {
            System.out.println("Students already exist. Skipping insertion.");
            return;
        }

        String address =  randomCity();
        String sql = "INSERT INTO student_source (studentId,name,age,city) VALUES (?,?,?,?)";

        PreparedStatement pstmt = conn.prepareStatement(sql);

        for (int i = 1; i <= count; i++) {

            pstmt.setInt(1, i);
            pstmt.setString(2, "Student_" + i);
            pstmt.setInt(3, 18 + (i % 5));
            pstmt.setString(4,randomCity());

            pstmt.addBatch();

            if (i % 500 == 0) {
                pstmt.executeBatch();
            }
        }

        pstmt.executeBatch();

        System.out.println(count + " records inserted successfully");
    }
    public void fullSyncToBackup(Connection conn) throws SQLException {

        // Step 1: Upsert (insert/update)
        String selectSQL = "SELECT * FROM student_source";
        String upsertSQL = """
            INSERT INTO student_backup (studentId, name, age,city)
            VALUES (?, ?, ?,?)
            ON DUPLICATE KEY UPDATE
            name = VALUES(name),
            age = VALUES(age),
                      city = VALUES(city)
           
            """;

        Statement selectStmt = conn.createStatement();
        PreparedStatement upsertStmt = conn.prepareStatement(upsertSQL);
        ResultSet rs = selectStmt.executeQuery(selectSQL);

        int batchSize = 500;
        int count = 0;

        while (rs.next()) {
            upsertStmt.setInt(1, rs.getInt("studentId"));
            upsertStmt.setString(2, rs.getString("name"));
            upsertStmt.setInt(3, rs.getInt("age"));
            upsertStmt.setString(4,"city");

            upsertStmt.addBatch();
            count++;

            if (count % batchSize == 0) {
                upsertStmt.executeBatch();
            }
        }

        upsertStmt.executeBatch();
        System.out.println(count + " records inserted/updated successfully");

        // Step 2: Delete removed records (handles empty source)
        String deleteSQL = """
            DELETE b FROM student_backup b
            LEFT JOIN student_source s ON b.studentId = s.studentId
            WHERE s.studentId IS NULL
            """;

        Statement deleteStmt = conn.createStatement();
        int deleted = deleteStmt.executeUpdate(deleteSQL);
        System.out.println(deleted + " records deleted from backup (if any)");

        String updateSQL = """
            DELETE b FROM student_backup b
            LEFT JOIN student_source s ON b.studentId = s.studentId
            WHERE s.studentId IS NULL
            """;

        Statement updateStmt = conn.createStatement();
        int update = updateStmt.executeUpdate(updateSQL);
        System.out.println(update + " records updated from backup (if any)");

    }

}