package model;

public class Student {

    private int studentId;
    private String name;
    private int age;
    private String city;

    public Student(int studentId, String name, int age,String city) {
        this.studentId = studentId;
        this.name = name;
        this.age = age;
        this.city = city;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
