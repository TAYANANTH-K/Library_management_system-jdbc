import java.sql.*;
import java.util.Scanner;

public class Admin {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n1. Add multiple books");
            System.out.println("2. Add single book");
            System.out.println("3. Update book availability");
            System.out.println("4. Delete book");
            System.out.println("5. View all books");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 1) {
                addMultipleBooks();
            } else if (choice == 2) {
                System.out.print("Enter Book Name: ");
                String name = sc.nextLine();
                System.out.print("Enter Author: ");
                String author = sc.nextLine();
                System.out.print("Enter Book Type: ");
                String type = sc.nextLine();
                addSingleBook(name, author, type);
            } else if (choice == 3) {
                System.out.print("Enter Book ID: ");
                int id = sc.nextInt();
                System.out.print("Enter availability (true/false): ");
                boolean available = sc.nextBoolean();
                updateBookAvailability(id, available);
            } else if (choice == 4) {
                System.out.print("Enter Book ID to delete: ");
                int id = sc.nextInt();
                deleteBook(id);
            } else if (choice == 5) {
                viewAllBooks();
            } else if (choice == 6) {
                System.out.println("Exiting...");
                break;
            } else {
                System.out.println("Invalid choice");
            }
        }

        sc.close();
    }

    public static void addMultipleBooks() {
        try {
            String[] bookNames = {
                    "The White Tiger", "Gitanjali", "Midnight's Children", "Train to Pakistan",
                    "The God of Small Things", "The Guide", "Palace of Illusions",
                    "A Suitable Boy", "Interpreter of Maladies", "The Lowland"
            };
            String[] authors = {
                    "Aravind Adiga", "Rabindranath Tagore", "Salman Rushdie", "Khushwant Singh",
                    "Arundhati Roy", "R.K. Narayan", "Chitra Banerjee Divakaruni",
                    "Vikram Seth", "Jhumpa Lahiri", "Jhumpa Lahiri"
            };
            String[] types = {
                    "Fiction", "Poetry", "Fiction", "Historical",
                    "Fiction", "Fiction", "Mythology",
                    "Fiction", "Fiction", "Fiction"
            };

            PreparedStatement pst = Library.con.prepareStatement(
                    "INSERT INTO Books(book_name, author, book_type) VALUES (?, ?, ?)"
            );

            for (int i = 0; i < bookNames.length; i++) {
                pst.setString(1, bookNames[i]);
                pst.setString(2, authors[i]);
                pst.setString(3, types[i]);
                pst.executeUpdate();
            }

            System.out.println("10 books added successfully");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void addSingleBook(String name, String author, String type) {
        try {
            PreparedStatement pst = Library.con.prepareStatement(
                    "INSERT INTO Books(book_name, author, book_type) VALUES (?, ?, ?)"
            );
            pst.setString(1, name);
            pst.setString(2, author);
            pst.setString(3, type);
            pst.executeUpdate();
            System.out.println("Book added successfully");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void updateBookAvailability(int id, boolean available) {
        try {
            PreparedStatement pst = Library.con.prepareStatement(
                    "UPDATE Books SET book_available=? WHERE book_id=?"
            );
            pst.setBoolean(1, available);
            pst.setInt(2, id);
            int rows = pst.executeUpdate();
            System.out.println(rows + " book(s) updated");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void deleteBook(int id) {
        try {
            PreparedStatement pst = Library.con.prepareStatement(
                    "DELETE FROM Books WHERE book_id=?"
            );
            pst.setInt(1, id);
            int rows = pst.executeUpdate();
            System.out.println(rows + " book(s) deleted");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void viewAllBooks() {
        try {
            Statement st = Library.con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM Books");

            System.out.printf("%-5s %-30s %-25s %-15s %-10s%n", "SNo", "Book Name", "Author", "Type", "Available");

            while (rs.next()) {
                System.out.printf("%-5d %-30s %-25s %-15s %-10s%n",
                        rs.getInt("book_id"),
                        rs.getString("book_name"),
                        rs.getString("author"),
                        rs.getString("book_type"),
                        rs.getBoolean("book_available"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
