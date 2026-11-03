
package org.example;

import org.example.ui.Authentication;

public class Main {

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println(" STUDENT DORMITORY AND UTILITY BILLING");
        System.out.println("==========================================");

        try {

            // Initialize Database
            DatabaseInitializer.initializeDatabase();

            System.out.println("Database initialized successfully!");

            // Start Authentication
            Authentication authentication = new Authentication();
            authentication.start();

        } catch (Exception e) {

            System.out.println("Application startup failed!");
            System.out.println("Error: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
