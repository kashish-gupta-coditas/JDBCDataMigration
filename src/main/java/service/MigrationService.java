package service;

import dao.StudentDAO;
import java.sql.Connection;

public class MigrationService {

    private final StudentDAO studentDAO = new StudentDAO();

    public void insertInitialData(Connection conn) {

        try {
            studentDAO.createTables(conn);
            studentDAO.insertStudents(conn,10000);

        } catch (Exception e) {
            System.out.println("Error inserting initial data: "+e.getMessage());
        }
    }

    public void insertStudent(Connection conn,int id,String name,int age,String city){

        try{
            studentDAO.insertStudent(conn,id,name,age,city);
        }
        catch(Exception e){
            System.out.println("Insert error : "+e.getMessage());
        }
    }

    public void updateStudent(Connection conn,int id,String name,int age,String city){

        try{
            studentDAO.updateStudent(conn,id,name,age,city);
        }
        catch(Exception e){
            System.out.println("Update error : "+e.getMessage());
        }
    }

    public void deleteStudent(Connection conn,int id){

        try{
            studentDAO.deleteStudent(conn,id);
        }
        catch(Exception e){
            System.out.println("Delete error : "+e.getMessage());
        }
    }

    public void migrate(Connection conn) {

        try {

            conn.setAutoCommit(false);

            studentDAO.fullSyncToBackup(conn);

            conn.commit();

            System.out.println("Migration completed successfully.");

        } catch (Exception e) {

            try {
                conn.rollback();
            } catch (Exception ex) {
                System.out.println("Transaction incomplete");
            }

            System.out.println("Error occurred: " + e.getMessage());
        }
    }
}