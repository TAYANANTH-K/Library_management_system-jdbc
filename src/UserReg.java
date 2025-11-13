import java.sql.*;
import java.util.*;

public class UserReg {

    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);

        System.out.println("Welcome to Library");
        System.out.println("Please enter your choice:");
        System.out.println("1. New user registration");
        System.out.println("2. Existing user login");

        int n = s.nextInt();
        s.nextLine();

        if (n == 1) {
            registerUser(s);
        } else if (n == 2) {
            loginUser(s);
        } else {
            System.out.println("Invalid choice.");
        }

    }

    static void registerUser(Scanner s) {
        try {
            System.out.println("Enter name:");
            String name = s.nextLine();
            System.out.println("Enter email:");
            String email = s.nextLine();
            System.out.println("Enter mobile number:");
            String mobile = s.nextLine();

            PreparedStatement pst = Library.con.prepareStatement(
                    "INSERT INTO User(name, email, phone) VALUES (?, ?, ?)"
            );
            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, mobile);
            pst.executeUpdate();

            System.out.println("Details added successfully. Welcome to the library!");
            CallableStatement cst = Library.con.prepareCall("{CALL getid(?, ?)}");
            cst.setString(1, email);
            cst.registerOutParameter(2, java.sql.Types.INTEGER);
            cst.execute();
            int ans = cst.getInt(2);
            BookWorks.userMenu(s, email, ans);


        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void loginUser(Scanner s) {
        System.out.println("Enter email:");
        String email = s.nextLine();

        try {
            PreparedStatement pst = Library.con.prepareStatement(
                    "SELECT * FROM User WHERE email=?"
            );
            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                System.out.println("Welcome: " + rs.getString("name"));
                BookWorks.userMenu(s, email,rs.getInt("s_no"));
            } else {
                System.out.println("No user found with that email.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
