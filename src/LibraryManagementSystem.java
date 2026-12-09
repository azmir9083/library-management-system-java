import java.util.ArrayList;
import java.util.Scanner;

class Book {
    private int id;
    private String title;
    private String author;
    private String genre;
    private int quantity;

    public Book(int id, String title, String author, String genre, int quantity) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.quantity = quantity;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    @Override
    public String toString() {
        return "[Book ID: " + id + ", Title: " + title + ", Author: " + author +
               ", Genre: " + genre + ", Quantity: " + quantity + "]";
    }
}

class Loan {
    private final int studentId;
    private final int bookId;

    public Loan(int studentId, int bookId) {
        this.studentId = studentId;
        this.bookId = bookId;
    }

    public int getStudentId() { return studentId; }
    public int getBookId() { return bookId; }
}

class Student {
    private int id;
    private String name;
    private String email;
    private String department;

    public Student(int id, String name, String email, String department) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
    }

    public int getId() { return id; }

    @Override
    public String toString() {
        return "[Student ID: " + id + ", Name: " + name + ", Email: " + email +
               ", Department: " + department + "]";
    }
}

public class LibraryManagementSystem {
    private static ArrayList<Book> books = new ArrayList<>();
    private static ArrayList<Student> students = new ArrayList<>();
    private static ArrayList<Loan> loans = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nLibrary Management System Menu:");
            System.out.println("1. Add Book");
            System.out.println("2. Display Books");
            System.out.println("3. Search Book");
            System.out.println("4. Add Student");
            System.out.println("5. View Students");
            System.out.println("6. Borrow Book");
            System.out.println("7. Return Book");
            System.out.println("8. Exit");
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    displayBooks();
                    break;
                case 3:
                    searchBook();
                    break;
                case 4:
                    addStudent();
                    break;
                case 5:
                    viewStudents();
                    break;
                case 6:
                    borrowBook();
                    break;
                case 7:
                    returnBook();
                    break;
                case 8:
                    System.out.println("Exiting... Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void addBook() {
        int id = readInt("Enter Book ID: ");
        if (findBook(id) != null) {
            System.out.println("A book with ID " + id + " already exists.");
            return;
        }
        System.out.print("Enter Title: ");
        String title = scanner.nextLine();
        System.out.print("Enter Author: ");
        String author = scanner.nextLine();
        System.out.print("Enter Genre: ");
        String genre = scanner.nextLine();
        int quantity = readNonNegativeInt("Enter Quantity: ");
        books.add(new Book(id, title, author, genre, quantity));
        System.out.println("Book added successfully!");
    }

    private static void displayBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available.");
        } else {
            books.forEach(System.out::println);
        }
    }

    private static void searchBook() {
        System.out.print("Enter title or author to search: ");
        String query = scanner.nextLine();
        boolean found = false;
        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(query) || book.getAuthor().equalsIgnoreCase(query)) {
                System.out.println(book);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No matching book found.");
        }
    }

    private static void addStudent() {
        int id = readInt("Enter Student ID: ");
        if (findStudent(id) != null) {
            System.out.println("A student with ID " + id + " already exists.");
            return;
        }
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Email: ");
        String email = scanner.nextLine();
        System.out.print("Enter Department: ");
        String department = scanner.nextLine();
        students.add(new Student(id, name, email, department));
        System.out.println("Student added successfully!");
    }

    private static void viewStudents() {
        if (students.isEmpty()) {
            System.out.println("No students registered.");
        } else {
            students.forEach(System.out::println);
        }
    }

    private static void borrowBook() {
        int studentId = readInt("Enter Student ID: ");
        int bookId = readInt("Enter Book ID: ");

        Student student = findStudent(studentId);
        Book book = findBook(bookId);

        if (student == null) {
            System.out.println("Invalid Student ID.");
        } else if (book == null || book.getQuantity() <= 0) {
            System.out.println("Book not available.");
        } else {
            book.setQuantity(book.getQuantity() - 1);
            loans.add(new Loan(studentId, bookId));
            System.out.println("Book borrowed successfully!");
        }
    }

    private static void returnBook() {
        int studentId = readInt("Enter Student ID: ");
        int bookId = readInt("Enter Book ID: ");
        Book book = findBook(bookId);
        Loan loan = loans.stream()
                .filter(l -> l.getStudentId() == studentId && l.getBookId() == bookId)
                .findFirst().orElse(null);
        if (book == null) {
            System.out.println("Invalid Book ID.");
        } else if (loan == null) {
            System.out.println("No record of student " + studentId + " borrowing book " + bookId + ".");
        } else {
            loans.remove(loan);
            book.setQuantity(book.getQuantity() + 1);
            System.out.println("Book returned successfully!");
        }
    }

    private static Book findBook(int id) {
        return books.stream().filter(b -> b.getId() == id).findFirst().orElse(null);
    }

    private static Student findStudent(int id) {
        return students.stream().filter(s -> s.getId() == id).findFirst().orElse(null);
    }

    /** Like readInt, but keeps asking until the number is 0 or more. */
    private static int readNonNegativeInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value >= 0) {
                return value;
            }
            System.out.println("Please enter 0 or a positive number.");
        }
    }

    /**
     * Reads a whole line and keeps asking until it is a valid integer,
     * so typing letters no longer crashes the program (InputMismatchException).
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                System.out.println("\nNo more input. Exiting.");
                System.exit(0);
            }
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }
}
