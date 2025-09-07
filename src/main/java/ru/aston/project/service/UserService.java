package ru.aston.project.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.aston.project.dao.UserDAO;
import ru.aston.project.dao.UserDAOImpl;
import ru.aston.project.entity.User;
import ru.aston.project.exception.UserServiceException;

import java.util.List;
import java.util.Optional;

public class UserService {
    private static final Logger logger = LogManager.getLogger(UserService.class);
    private  UserDAO userDAO = new UserDAOImpl();

    public UserService(UserDAO userDAO) { this.userDAO = userDAO; }

    public void setUserDAO(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User createUser(String name, String email, int age) throws UserServiceException {
        logger.info("Creating user: name={}, email={}, age={}", name, email, age);
        validateUserData(name, email, age);

        User user = new User(name, email, age);
        User savedUser = userDAO.save(user);
        logger.info("User created successfully: {}", savedUser);
        return savedUser;
    }

    public Optional<User> findUserById(Long id) throws UserServiceException {
        logger.info("Finding user by ID: {}", id);
        if (id == null || id <= 0) {
            throw new UserServiceException("Invalid user ID: " + id);
        }
        return userDAO.findById(id);
    }

    public List<User> findAllUsers() throws UserServiceException {
        logger.info("Finding all users");
        return userDAO.findAll();
    }

    public User updateUser(Long id, String name, String email, Integer age) throws UserServiceException {
        logger.info("Updating user: id={}, name={}, email={}, age={}", id, name, email, age);
        if (id == null || id <= 0) {
            throw new UserServiceException("Invalid user ID: " + id);
        }

        Optional<User> existingUser = userDAO.findById(id);
        logger.info("findById called for id={}", id);
        if (existingUser.isEmpty()) {
            throw new UserServiceException("User not found with ID: " + id);
        }

        User user = existingUser.get();
        if (name != null && !name.trim().isEmpty()) {
            user.setName(name);
        }
        if (email != null && !email.trim().isEmpty()) {
            user.setEmail(email);
        }
        if (age != null) {
            if (age <= 0) {
                throw new UserServiceException("Age must be positive");
            }
            user.setAge(age);
        }

        User updatedUser = userDAO.update(user);
        logger.info("User updated successfully: {}", updatedUser);
        return updatedUser;
    }

    public void deleteUser(Long id) throws UserServiceException {
        logger.info("Deleting user by ID: {}", id);
        if (id == null || id <= 0) {
            throw new UserServiceException("Invalid user ID: " + id);
        }
        userDAO.delete(id);
        logger.info("User deleted successfully");
    }

    public Optional<User> findUserByEmail(String email) throws UserServiceException {
        logger.info("Finding user by email: {}", email);
        if (email == null || email.trim().isEmpty()) {
            throw new UserServiceException("Email cannot be empty");
        }
        return userDAO.findByEmail(email);
    }

    public List<User> findUsersByName(String name) throws UserServiceException {
        logger.info("Finding users by name: {}", name);
        if (name == null || name.trim().isEmpty()) {
            throw new UserServiceException("Name cannot be empty");
        }
        return userDAO.findByName(name);
    }

    private void validateUserData(String name, String email, int age) throws UserServiceException {
        if (name == null || name.trim().isEmpty()) {
            throw new UserServiceException("Name cannot be empty");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new UserServiceException("Email cannot be empty");
        }
        if (age <= 0) {
            throw new UserServiceException("Age must be positive");
        }
    }
}
