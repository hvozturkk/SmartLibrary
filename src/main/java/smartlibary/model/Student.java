package smartlibrary.model;

public class Student {
    private int id;
    private String name;
    private String department;

    public Student() {}

    public Student(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public Student(String name, String department) {
