package smartlibrary;

import smartlibrary.db.Database;
import smartlibrary.model.Book;
import smartlibrary.model.Loan;
import smartlibrary.model.Student;
import smartlibrary.repository.BookRepository;
import smartlibrary.repository.LoanRepository;
import smartlibrary.repository.StudentRepository;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Database db = new Database();
        db.init();

        BookRepository bookRepo = new BookRepository(db);
        StudentRepository studentRepo = new StudentRepository(db);
        LoanRepository loanRepo = new LoanRepository(db);

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== SmartLibrary ===");
            System.out.println("1) Kitap Ekle");
            System.out.println("2) Kitapları Listele");
            System.out.println("3) Öğrenci Ekle");
            System.out.println("4) Öğrencileri Listele");
            System.out.println("5) Kitap Ödünç Ver");
            System.out.println("6) Ödünç Listesini Görüntüle");
            System.out.println("7) Kitap Geri Teslim Al");
            System.out.println("0) Çıkış");
            System.out.print("Seçim: ");

            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> addBook(sc, bookRepo);
                case "2" -> listBooks(bookRepo);
                case "3" -> addStudent(sc, studentRepo);
                case "4" -> listStudents(studentRepo);
                case "5" -> loanBook(sc, bookRepo, studentRepo, loanRepo);
                case "6" -> listLoans(loanRepo);
                case "7" -> returnBook(sc, loanRepo);
                case "0" -> {
                    System.out.println("Çıkış yapıldı.");
                    return;
                }
                default -> System.out.println("Hatalı seçim.");
            }
        }
    }

    private static void addBook(Scanner sc, BookRepository repo) {
        System.out.print("Başlık (title): ");
        String title = sc.nextLine();
        System.out.print("Yazar (author): ");
        String author = sc.nextLine();
        System.out.print("Yıl (year): ");
        int year = parseIntSafe(sc.nextLine());

        repo.add(new Book(title, author, year));
        System.out.println("Kitap eklendi.");
    }

    private static void listBooks(BookRepository repo) {
        List<Book> books = repo.getAll();
        System.out.println("\n--- Kitaplar ---");
        if (books.isEmpty()) {
            System.out.println("Kayıt yok.");
            return;
        }
        for (Book b : books) {
            System.out.printf("%d | %s | %s | %d%n", b.getId(), b.getTitle(), b.getAuthor(), b.getYear());
        }
    }

    private static void addStudent(Scanner sc, StudentRepository repo) {
        System.out.print("Ad Soyad (name): ");
        String name = sc.nextLine();
        System.out.print("Bölüm (department): ");
        String dept = sc.nextLine();

        repo.add(new Student(name, dept));
        System.out.println("Öğrenci eklendi.");
    }

    private static void listStudents(StudentRepository repo) {
        List<Student> students = repo.getAll();
        System.out.println("\n--- Öğrenciler ---");
        if (students.isEmpty()) {
            System.out.println("Kayıt yok.");
            return;
        }
        for (Student s : students) {
            System.out.printf("%d | %s | %s%n", s.getId(), s.getName(), s.getDepartment());
        }
    }

    private static void loanBook(Scanner sc,
                                 BookRepository bookRepo,
                                 StudentRepository studentRepo,
                                 LoanRepository loanRepo) {

        System.out.print("Öğrenci ID: ");
        int studentId = parseIntSafe(sc.nextLine());
        if (studentRepo.getById(studentId) == null) {
            System.out.println("Öğrenci bulunamadı!");
            return;
        }

        System.out.print("Kitap ID: ");
        int bookId = parseIntSafe(sc.nextLine());
        if (bookRepo.getById(bookId) == null) {
            System.out.println("Kitap bulunamadı!");
            return;
        }

        if (loanRepo.isBookCurrentlyLoaned(bookId)) {
            System.out.println("Bu kitap şu an ödünçte! (Teslim alınmadan tekrar verilemez)");
            return;
        }

        System.out.print("Ödünç Tarihi (YYYY-MM-DD): ");
        String dateBorrowed = sc.nextLine().trim();

        loanRepo.add(new Loan(bookId, studentId, dateBorrowed));
        System.out.println("Ödünç verme işlemi tamam.");
    }

    private static void listLoans(LoanRepository repo) {
        List<Loan> loans = repo.getAll();
        System.out.println("\n--- Ödünçler ---");
        if (loans.isEmpty()) {
            System.out.println("Kayıt yok.");
            return;
        }
        for (Loan l : loans) {
            System.out.printf("%d | bookId=%d | studentId=%d | borrowed=%s | returned=%s%n",
                    l.getId(), l.getBookId(), l.getStudentId(), l.getDateBorrowed(), l.getDateReturned());
        }
    }

    private static void returnBook(Scanner sc, LoanRepository repo) {
        System.out.print("Teslim alınacak Kitap ID: ");
        int bookId = parseIntSafe(sc.nextLine());
        System.out.print("Teslim Tarihi (YYYY-MM-DD): ");
        String dateReturned = sc.nextLine().trim();

        boolean ok = repo.returnBook(bookId, dateReturned);
        if (ok) System.out.println("Kitap teslim alındı (dateReturned güncellendi).");
        else System.out.println("Bu kitap için açık ödünç kaydı bulunamadı.");
    }

    private static int parseIntSafe(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return 0; }
    }
}
