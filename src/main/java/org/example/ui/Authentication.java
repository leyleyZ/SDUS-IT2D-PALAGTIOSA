
package org.example.ui;

import org.example.dao.UserDao;
import org.example.model.User;

import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.example.dao.DatabaseConnection;

public class Authentication {

    private final Scanner scanner = new Scanner(System.in);
    private final UserDao userDao = new UserDao();

    // MAIN AUTHENTICATION MENU
    public void start() {

        while (true) {

            System.out.println("\n======================================");
            System.out.println("       STUDENT DORMITORY SYSTEM");
            System.out.println("======================================");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Exit");
            System.out.println("======================================");

            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    login();
                    break;

                case "2":
                    register();
                    break;

                case "0":
                    System.out.println("Thank you for using the system!");
                    return;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }

    // LOGIN
    private void login() {

        System.out.println("\n========== USER LOGIN ==========");

        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        User loggedInUser = userDao.authenticate(username, password);

        if (loggedInUser == null) {
            System.out.println("Invalid username or password!");
            return;
        }

        // CHECK ACCOUNT STATUS
        if (!loggedInUser.getStatus().equalsIgnoreCase("APPROVED")) {

            System.out.println("\nYour account is still pending approval.");
            System.out.println("Please wait for the administrator.");
            return;
        }

        System.out.println("\nLogin successful!");
        System.out.println("Welcome, " + loggedInUser.getUsername());
        System.out.println("Role: " + loggedInUser.getRole());

        // ROLE-BASED MENU
        switch (loggedInUser.getRole().toUpperCase()) {

            case "ADMIN":

                AdminMenu adminMenu =
                        new AdminMenu(loggedInUser, scanner);

                adminMenu.start();
                break;

            case "STUDENT":

                System.out.println("\n========== STUDENT MENU ==========");
                System.out.println("Welcome Student!");
                System.out.println("Student menu is not yet configured.");
                break;

            case "TEACHER":

                System.out.println("\n========== TEACHER MENU ==========");
                System.out.println("Welcome Teacher!");
                System.out.println("Teacher menu is not yet configured.");
                break;

            default:
                System.out.println("Unknown user role!");
        }
    }

    // REGISTER
    private void register() {

        System.out.println("\n========== USER REGISTRATION ==========");

        System.out.print("Enter Username: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty!");
            return;
        }

        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        if (password.isEmpty()) {
            System.out.println("Password cannot be empty!");
            return;
        }

        String role = "STUDENT";
        String status = "PENDING";

        String sql = """
                INSERT INTO users (username, password, roles, status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);
            ps.setString(4, status);

            ps.executeUpdate();

            System.out.println("\nRegistration successful!");
            System.out.println("Username: " + username);
            System.out.println("Role: STUDENT");
            System.out.println("Status: PENDING");
            System.out.println("Please wait for admin approval.");

        } catch (SQLException e) {

            if (e.getMessage().toLowerCase().contains("unique")) {
                System.out.println("Username already exists!");
            } else {
                System.out.println("Registration error: " + e.getMessage());
            }
        }
    }
}
