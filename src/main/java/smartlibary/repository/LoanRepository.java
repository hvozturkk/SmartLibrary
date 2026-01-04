package smartlibrary.repository;

import smartlibrary.db.Database;
import smartlibrary.model.Loan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanRepository {
    private final Database db;

    public LoanRepository(Database db) {
        this.db = db;
    }

    public void add(Loan loan) {
        String sql = "INSERT INTO loans(bookId, studentId, dateBorrowed, dateReturned) VALUES(?,?,?,?)";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getStudentId());
            ps.setString(3, loan.getDateBorrowed());
            ps.setString(4, loan.getDateReturned()); // null olabilir
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Loan add error: " + e.getMessage());
        }
    }

    public void update(Loan loan) {
        String sql = "UPDATE loans SET bookId=?, studentId=?, dateBorrowed=?, dateReturned=? WHERE id=?";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getStudentId());
            ps.setString(3, loan.getDateBorrowed());
            ps.setString(4, loan.getDateReturned());
            ps.setInt(5, loan.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Loan update error: " + e.getMessage());
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM loans WHERE id=?";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Loan delete error: " + e.getMessage());
        }
    }

    public Loan getById(int id) {
        String sql = "SELECT * FROM loans WHERE id=?";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Loan(
                            rs.getInt("id"),
                            rs.getInt("bookId"),
                            rs.getInt("studentId"),
                            rs.getString("dateBorrowed"),
                            rs.getString("dateReturned")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Loan getById error: " + e.getMessage());
        }
        return null;
    }

    public List<Loan> getAll() {
        List<Loan> list = new ArrayList<>();
        String sql = "SELECT * FROM loans";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Loan(
                        rs.getInt("id"),
                        rs.getInt("bookId"),
                        rs.getInt("studentId"),
                        rs.getString("dateBorrowed"),
                        rs.getString("dateReturned")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Loan getAll error: " + e.getMessage());
        }
        return list;
    }

    public boolean isBookCurrentlyLoaned(int bookId) {
        String sql = "SELECT COUNT(*) AS c FROM loans WHERE bookId=? AND (dateReturned IS NULL OR dateReturned='')";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("c") > 0;
            }
        } catch (SQLException e) {
            System.out.println("Loan check error: " + e.getMessage());
        }
        return false;
    }

    public boolean returnBook(int bookId, String dateReturned) {
        String sql = "UPDATE loans SET dateReturned=? WHERE bookId=? AND (dateReturned IS NULL OR dateReturned='')";
        try (Connection conn = db.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dateReturned);
            ps.setInt(2, bookId);
            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            System.out.println("Return book error: " + e.getMessage());
        }
        return false;
    }
}
