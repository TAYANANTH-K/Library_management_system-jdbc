import java.sql.*;
import java.util.*;

public class BookWorks {
    static int userid;

    public static void userMenu(Scanner s, String email, int idd) throws SQLException {
        userid = idd;

        while (true) {
            System.out.println("\n1. Borrow book\n2. Return book\n3. Search book\n4. Get book list\n5. Quit");
            System.out.print("Enter your choice: ");
            int inp = s.nextInt();
            s.nextLine();

            switch (inp) {
                case 1:
                    Borrow(s);
                    break;
                case 2:
                    Return(s);
                    break;
                case 3:
                    searchBook(s);
                    break;
                case 4:
                    Booklist();
                    break;
                case 5:
                    System.out.println("Exiting user menu...");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    public static void searchBook(Scanner s) {
        System.out.print("Enter book name to search: ");
        String name = s.nextLine();

        try {
            PreparedStatement pst = Library.con.prepareStatement(
                    "SELECT * FROM books WHERE book_name LIKE ? AND book_available = TRUE"
            );
            pst.setString(1, "%" + name + "%");
            ResultSet rs = pst.executeQuery();

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("Book ID: " + rs.getInt("book_id"));
                System.out.println("Book Name: " + rs.getString("book_name"));
                System.out.println("Author: " + rs.getString("author"));
                System.out.println("Available: " + rs.getBoolean("book_available"));
                System.out.println("-----------------------------");
            }

            if (!found) {
                System.out.println("No book found matching that name.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void Borrow(Scanner s) {
        try {
            System.out.print("Enter the book ID to borrow: ");
            int id = s.nextInt();

            Statement st = Library.con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM books WHERE book_id = " + id);

            if (rs.next() && rs.getBoolean("book_available")) {
                PreparedStatement ps = Library.con.prepareStatement(
                        "INSERT INTO borrow (user_id, borrow_date, book_id) VALUES (?, ?, ?)"
                );
                ps.setInt(1, userid);
                ps.setDate(2, new java.sql.Date(new java.util.Date().getTime()));
                ps.setInt(3, id);
                ps.executeUpdate();

                CallableStatement cs = Library.con.prepareCall("{call makes(?)}");
                cs.setInt(1, id);
                cs.execute();

                System.out.println("Book borrowed successfully!");
            } else {
                System.out.println("Book not available or invalid book ID.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void Booklist() throws SQLException {
        Statement st = Library.con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM books");

        System.out.printf("%-5s %-30s %-25s %-15s %-10s%n", "ID", "Book Name", "Author", "Type", "Available");

        while (rs.next()) {
            System.out.printf("%-5d %-30s %-25s %-15s %-10s%n",
                    rs.getInt("book_id"),
                    rs.getString("book_name"),
                    rs.getString("author"),
                    rs.getString("book_type"),
                    rs.getBoolean("book_available"));
        }
    }

 static  void Return(Scanner s) throws SQLException {
        Statement st = Library.con.createStatement();
     System.out.println("Enter book ID to return: ");
     int id = s.nextInt();

     String query="Select * from books where book_id = " + id;
     ResultSet rs = st.executeQuery(query);
//rs.next();
     if(rs.next())
     {
         boolean b=rs.getBoolean("book_available");
         if(b)
         {
             System.out.println("Book id you entered is wrong");
         }
         else
         {
             CallableStatement cs = Library.con.prepareCall("{call retu(?)}");
             cs.setInt(1, id);
             cs.execute();

             System.out.println("Book returned successfully!");
         }
     }

 }

}
