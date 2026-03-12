package dao;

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
                    city VARCHAR(50)
                )
                """;

        String backupTable = """
                CREATE TABLE IF NOT EXISTS student_backup (
                    studentId INT PRIMARY KEY,
                    name VARCHAR(100),
                    age INT,
                    city VARCHAR(50)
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

    // Insert single student (for menu)
    public void insertStudent(Connection conn,int id,String name,int age,String city) throws SQLException {

        String sql = "INSERT INTO student_source VALUES(?,?,?,?)";

        PreparedStatement pstmt = conn.prepareStatement(sql);

        pstmt.setInt(1,id);
        pstmt.setString(2,name);
        pstmt.setInt(3,age);
        pstmt.setString(4,city);

        pstmt.executeUpdate();

        System.out.println("Student inserted successfully.");
    }

    // Update student
    public void updateStudent(Connection conn,int id,String name,int age,String city) throws SQLException {

        String sql = "UPDATE student_source SET name=?,age=?,city=? WHERE studentId=?";

        PreparedStatement pstmt = conn.prepareStatement(sql);

        pstmt.setString(1,name);
        pstmt.setInt(2,age);
        pstmt.setString(3,city);
        pstmt.setInt(4,id);

        int rows = pstmt.executeUpdate();

        if(rows>0)
            System.out.println("Student updated successfully.");
        else
            System.out.println("Student not found.");
    }

    // Delete student
    public void deleteStudent(Connection conn,int id) throws SQLException {

        String sql = "DELETE FROM student_source WHERE studentId=?";

        PreparedStatement pstmt = conn.prepareStatement(sql);

        pstmt.setInt(1,id);

        int rows = pstmt.executeUpdate();

        if(rows>0)
            System.out.println("Student deleted successfully.");
        else
            System.out.println("Student not found.");
    }

    public void insertStudents(Connection conn, int count) throws SQLException {

        int existingRecords = countStudents(conn);

        if (existingRecords >= count) {
            System.out.println("Students already exist. Skipping insertion.");
            return;
        }

        String sql = "INSERT INTO student_source VALUES (?,?,?,?)";

        PreparedStatement pstmt = conn.prepareStatement(sql);

        for (int i = 1; i <= count; i++) {

            pstmt.setInt(1, i);
            pstmt.setString(2, "Student_" + i);
            pstmt.setInt(3, 18 + (i % 5));
            pstmt.setString(4, randomCity());

            pstmt.addBatch();

            if (i % 1000 == 0) {
                pstmt.executeBatch();
            }
        }

        pstmt.executeBatch();

        System.out.println(count + " records inserted successfully");
    }

    public void fullSyncToBackup(Connection conn) throws SQLException {

        String selectSQL = "SELECT * FROM student_source";

        String upsertSQL = """
            INSERT INTO student_backup (studentId, name, age, city)
            VALUES (?, ?, ?, ?)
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
            upsertStmt.setString(4, rs.getString("city"));

            upsertStmt.addBatch();
            count++;

            if (count % batchSize == 0) {
                upsertStmt.executeBatch();
            }
        }

        upsertStmt.executeBatch();

        System.out.println(count + " records inserted/updated successfully");

        String deleteSQL = """
            DELETE b FROM student_backup b
            LEFT JOIN student_source s ON b.studentId = s.studentId
            WHERE s.studentId IS NULL
            """;

        Statement deleteStmt = conn.createStatement();

        int deleted = deleteStmt.executeUpdate(deleteSQL);

        System.out.println(deleted + " records deleted from backup");
    }
}