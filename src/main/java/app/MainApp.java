package app;

import config.DBConnection;
import service.MigrationService;

import java.sql.Connection;
import java.util.Scanner;

public class MainApp {

    public static void main(String[] args) {

        try(Connection conn = DBConnection.getConnection();
            Scanner sc = new Scanner(System.in)){

            MigrationService service = new MigrationService();

            System.out.println("Connected to database");

            service.insertInitialData(conn);

            int choice;

            do{

                System.out.println("\n===== MENU =====");
                System.out.println("1 Insert Student");
                System.out.println("2 Update Student");
                System.out.println("3 Delete Student");
                System.out.println("4 Migrate Data");
                System.out.println("5 Exit");

                System.out.print("Enter choice: ");
                choice = sc.nextInt();

                switch(choice){

                    case 1:

                        System.out.print("ID: ");
                        int id = sc.nextInt();

                        sc.nextLine();

                        System.out.print("Name: ");
                        String name = sc.nextLine();

                        System.out.print("Age: ");
                        int age = sc.nextInt();

                        sc.nextLine();

                        System.out.print("City: ");
                        String city = sc.nextLine();

                        service.insertStudent(conn,id,name,age,city);

                        break;

                    case 2:

                        System.out.print("Student ID: ");
                        int uid = sc.nextInt();

                        sc.nextLine();

                        System.out.print("New Name: ");
                        String uname = sc.nextLine();

                        System.out.print("New Age: ");
                        int uage = sc.nextInt();

                        sc.nextLine();

                        System.out.print("New City: ");
                        String ucity = sc.nextLine();

                        service.updateStudent(conn,uid,uname,uage,ucity);

                        break;

                    case 3:

                        System.out.print("Student ID: ");
                        int did = sc.nextInt();

                        service.deleteStudent(conn,did);

                        break;

                    case 4:

                        service.migrate(conn);

                        break;

                }

            }while(choice!=5);

            System.out.println("Application closed");

        }
        catch(Exception e){
            System.out.println("Error : "+e.getMessage());
        }
    }
}