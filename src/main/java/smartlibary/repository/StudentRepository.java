package smartlibrary.repository;

import smartlibrary.db.Database;
import smartlibrary.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {
    private final Database db;

    public StudentRepository(Database db) {
        this.db = db;
    }

    public void add(Student student) {
        String sql = "INSERT INTO students(name, department) VALUES(?,?)";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getDepartment());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Student add error: " + e.getMessage());
        }
    }

    public void update(Student student) {
        String sql = "UPDATE students SET name=?, department=? WHERE id=?";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getDepartment());
            ps.setInt(3, student.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Student update error: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Student delete error: " + e.getMessage());
        }
    }

    public Student getById(int id) {
        String sql = "SELECT * FROM students WHERE id=?";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("department")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Student getById error: " + e.getMessage());
        }
        return null;
    }

    public List<Student> getAll() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("department")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Student getAll error: " + e.getMessage());
        }
        return list;
    }
}
