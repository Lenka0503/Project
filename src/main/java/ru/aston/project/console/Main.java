package ru.aston.project.console;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.aston.project.dao.UserDAO;
import ru.aston.project.dao.UserDAOImpl;
import ru.aston.project.entity.User;
import ru.aston.project.exception.UserServiceException;
import ru.aston.project.service.UserService;
import ru.aston.project.util.HibernateUtil;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Logger logger = LogManager.getLogger(Main.class);
    private static final UserDAO userDAO = new UserDAOImpl();
    private static final UserService userService = new UserService(userDAO);
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            logger.info("Starting User Service Application");
            showMenu();
            HibernateUtil.shutdown();
            logger.info("Application stopped");
        } catch (Exception e) {
            logger.error("Application error", e);
            System.err.println("Critical error: " + e.getMessage());
        }
    }

    private static void showMenu() {
        boolean running = true;

        while (running) {
            System.out.println("\n=== User Service Menu ===");
            System.out.println("1. Create User");
            System.out.println("2. Find User by ID");
            System.out.println("3. Find All Users");
            System.out.println("4. Update User");
            System.out.println("5. Delete User");
            System.out.println("6. Find User by Email");
            System.out.println("7. Find Users by Name");
            System.out.println("8. Exit");
            System.out.print("Choose an option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        createUser();
                        break;
                    case 2:
                        findUserById();
                        break;
                    case 3:
                        findAllUsers();
                        break;
                    case 4:
                        updateUser();
                        break;
                    case 5:
                        deleteUser();
                        break;
                    case 6:
                        findUserByEmail();
                        break;
                    case 7:
                        findUsersByName();
                        break;
                    case 8:
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (UserServiceException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    private static void createUser() {
        System.out.println("\n--- Create User ---");

        System.out.print("Enter name: ");
        String name = scanner.nextLine();

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        System.out.print("Enter age: ");
        int age = Integer.parseInt(scanner.nextLine());

        try {
            User savedUser = userService.createUser(name, email, age);
            System.out.println("User created successfully: " + savedUser);
        } catch (UserServiceException e) {
            System.out.println("Failed to create user: " + e.getMessage());
        }
    }

    private static void findUserById() {
        System.out.println("\n--- Find User by ID ---");
        System.out.print("Enter user ID: ");
        Long id = Long.parseLong(scanner.nextLine());

        try {
            Optional<User> user = userService.findUserById(id);
            if (user.isPresent()) {
                System.out.println("User found: " + user.get());
            } else {
                System.out.println("User not found with ID: " + id);
            }
        } catch (UserServiceException e) {
            System.out.println("Error finding user: " + e.getMessage());
        }
    }

    private static void findAllUsers() {
        System.out.println("\n--- All Users ---");

        try {
            List<User> users = userService.findAllUsers();
            if (users.isEmpty()) {
                System.out.println("No users found.");
            } else {
                users.forEach(System.out::println);
            }
        } catch (UserServiceException e) {
            System.out.println("Error retrieving users: " + e.getMessage());
        }
    }

    private static void updateUser() {
        System.out.println("\n--- Update User ---");

        System.out.print("Enter user ID to update: ");
        Long id = Long.parseLong(scanner.nextLine());

        System.out.print("Enter new name (leave empty to keep current): ");
        String name = scanner.nextLine();

        System.out.print("Enter new email (leave empty to keep current): ");
        String email = scanner.nextLine();

        System.out.print("Enter new age (leave empty to keep current): ");
        String ageInput = scanner.nextLine();
        Integer age = ageInput.trim().isEmpty() ? null : Integer.parseInt(ageInput);

        try {
            User updatedUser = userService.updateUser(id, name, email, age);
            System.out.println("User updated successfully: " + updatedUser);
        } catch (UserServiceException e) {
            System.out.println("Failed to update user: " + e.getMessage());
        }
    }

    private static void deleteUser() {
        System.out.println("\n--- Delete User ---");

        System.out.print("Enter user ID to delete: ");
        Long id = Long.parseLong(scanner.nextLine());

        try {
            userService.deleteUser(id);
            System.out.println("User deleted successfully");
        } catch (UserServiceException e) {
            System.out.println("Failed to delete user: " + e.getMessage());
        }
    }

    private static void findUserByEmail() {
        System.out.println("\n--- Find User by Email ---");

        System.out.print("Enter email: ");
        String email = scanner.nextLine();

        try {
            Optional<User> user = userService.findUserByEmail(email);
            if (user.isPresent()) {
                System.out.println("User found: " + user.get());
            } else {
                System.out.println("User not found with email: " + email);
            }
        } catch (UserServiceException e) {
            System.out.println("Error finding user: " + e.getMessage());
        }
    }

    private static void findUsersByName() {
        System.out.println("\n--- Find Users by Name ---");

        System.out.print("Enter name : ");
        String name = scanner.nextLine();

        try {
            List<User> users = userService.findUsersByName(name);
            if (users.isEmpty()) {
                System.out.println("No users found with name containing: " + name);
            } else {
                users.forEach(System.out::println);
            }
        } catch (UserServiceException e) {
            System.out.println("Error finding users: " + e.getMessage());
        }
    }
}
