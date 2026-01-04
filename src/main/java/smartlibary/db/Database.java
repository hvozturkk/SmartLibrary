package smartlibrary.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:library.db";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public void init() {
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS books(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT,
                    author TEXT,
                    year INTEGER
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS students(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT,
                    department TEXT
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS loans(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    bookId INTEGER,
                    studentId INTEGER,
                    dateBorrowed TEXT,
                    dateReturned TEXT
                )
            """);

        } catch (SQLException e) {
            System.out.println("DB error: " + e.getMessage());
        }
    }
}
