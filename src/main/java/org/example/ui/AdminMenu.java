
package org.example.ui;

import org.example.dao.UserDao;
import org.example.model.User;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private final User currentAdmin;
    private final Scanner scanner;
    private final UserDao userDao;

    public AdminMenu(User currentAdmin, Scanner scanner) {
        this.currentAdmin = currentAdmin;
        this.scanner = scanner;
        this.userDao = new UserDao();
    }

    // MAIN ADMIN MENU
    public void start() {

        int choice;

        do {
            System.out.println("\n======================================");
            System.out.println("             ADMIN MENU");
            System.out.println("======================================");
            System.out.println("1. View All System Users");
            System.out.println("2. View Pending Registrations");
            System.out.println("3. Approve User Account");
            System.out.println("4. Update User Role and Status");
            System.out.println("0. Logout");
            System.out.println("======================================");

            choice = readIntInput("Enter choice: ");

            switch (choice) {

                case 1:
                    displayAllUsers();
                    break;

                case 2:
                    displayPendingUsers();
                    break;

                case 3:
                    approveUserAccount();
                    break;

                case 4:
                    updateUser();
                    break;

                case 0:
                    System.out.println("Logging out...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 0);
    }

    // 1. VIEW ALL SYSTEM USERS
    private void displayAllUsers() {

        List<User> users = userDao.getAllUsers();

        System.out.println("\n========== ALL SYSTEM USERS ==========");

        printUserTable(users);
    }

    // 2. VIEW PENDING REGISTRATIONS
    private void displayPendingUsers() {

        List<User> users = userDao.getPendingUsers();

        System.out.println("\n========== PENDING REGISTRATIONS ==========");

        printUserTable(users);

        if (users.isEmpty()) {
            System.out.println("No pending registrations found.");
        }
    }

    // REUSABLE USER TABLE
    private void printUserTable(List<User> users) {

        System.out.printf("%-8s %-20s %-15s %-15s%n",
                "ID", "USERNAME", "ROLE", "STATUS");

        System.out.println("------------------------------------------------------------");

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        for (User user : users) {

            System.out.printf("%-8d %-20s %-15s %-15s%n",
                    user.getId(),
                    user.getUsername(),
                    user.getRole(),
                    user.getStatus());
        }

        System.out.println("------------------------------------------------------------");
    }

    // 3. APPROVE USER ACCOUNT
    private void approveUserAccount() {

        System.out.println("\n========== APPROVE USER ACCOUNT ==========");

        displayPendingUsers();

        int userId = readIntInput(
                "Enter User ID to approve (0 to cancel): ");

        if (userId == 0) {
            System.out.println("Approval cancelled.");
            return;
        }

        User selectedUser = findUser(userId);

        if (selectedUser == null) {
            System.out.println("User ID not found!");
            return;
        }

        if (!selectedUser.getStatus().equalsIgnoreCase("PENDING")) {
            System.out.println("This account is not pending approval.");
            return;
        }

        System.out.println("Selected User: " + selectedUser.getUsername());

        System.out.print("Approve this account? (Y/N): ");

        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("0") ||
                confirmation.equalsIgnoreCase("N")) {

            System.out.println("Approval cancelled.");
            return;
        }

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Invalid choice. Approval cancelled.");
            return;
        }

        boolean approved = userDao.approveUser(userId);

        if (approved) {
            System.out.println("\nSUCCESS: User account approved!");
            System.out.println("Username: " + selectedUser.getUsername());
            System.out.println("New Status: APPROVED");
        } else {
            System.out.println("Failed to approve user account.");
        }
    }

    // 4. UPDATE USER ROLE AND STATUS
    private void updateUser() {

        System.out.println("\n========== UPDATE USER ==========");

        displayAllUsers();

        int targetUserId = readIntInput(
                "Enter Target User ID (0 to cancel): ");

        if (targetUserId == 0) {
            System.out.println("Update cancelled.");
            return;
        }

        // PREVENT ADMIN FROM EDITING OWN ACCOUNT
        if (targetUserId == currentAdmin.getId()) {

            System.out.println(
                    "WARNING: Modifying the currently active admin account is restricted.");

            return;
        }

        User selectedUser = findUser(targetUserId);

        if (selectedUser == null) {
            System.out.println("User ID not found!");
            return;
        }

        System.out.println("\nSelected User: " + selectedUser.getUsername());
        System.out.println("Current Role: " + selectedUser.getRole());
        System.out.println("Current Status: " + selectedUser.getStatus());

        String newRole = readValidRole();

        if (newRole == null) {
            System.out.println("Update cancelled.");
            return;
        }

        String newStatus = readValidStatus();

        if (newStatus == null) {
            System.out.println("Update cancelled.");
            return;
        }

        boolean updated = userDao.updateUserRoleAndStatus(
                targetUserId, newRole, newStatus);

        if (updated) {

            System.out.println("\n========== UPDATE SUCCESS ==========");
            System.out.println("User ID: " + targetUserId);
            System.out.println("New Role: " + newRole);
            System.out.println("New Status: " + newStatus);
            System.out.println("SUCCESS: User updated successfully!");

        } else {
            System.out.println("Failed to update user!");
        }
    }

    // FIND USER BY ID
    private User findUser(int userId) {

        for (User user : userDao.getAllUsers()) {

            if (user.getId() == userId) {
                return user;
            }
        }

        return null;
    }

    // INTEGER INPUT VALIDATION
    private int readIntInput(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);

            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input! Please enter a number.");
            }
        }
    }

    // ROLE VALIDATION
    private String readValidRole() {

        while (true) {

            System.out.print(
                    "Enter New Role (STUDENT/TEACHER/ADMIN) or 0 to cancel: ");

            String role = scanner.nextLine().trim().toUpperCase();

            if (role.equals("0")) {
                return null;
            }

            if (role.equals("STUDENT") ||
                    role.equals("TEACHER") ||
                    role.equals("ADMIN")) {

                return role;
            }

            System.out.println("Invalid role! Please try again.");
        }
    }

    // STATUS VALIDATION
    private String readValidStatus() {

        while (true) {

            System.out.print(
                    "Enter New Status (APPROVED/PENDING) or 0 to cancel: ");

            String status = scanner.nextLine().trim().toUpperCase();

            if (status.equals("0")) {
                return null;
            }

            if (status.equals("APPROVED") ||
                    status.equals("PENDING")) {

                return status;
            }

            System.out.println("Invalid status! Please try again.");
        }
    }
}
