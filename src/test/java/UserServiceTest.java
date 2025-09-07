import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.aston.project.dao.UserDAO;
import ru.aston.project.entity.User;
import ru.aston.project.exception.UserServiceException;
import ru.aston.project.service.UserService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDAO userDAO;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("User1", "user1@gmail.com", 35);
    }

    @Test
    void testCreateUser_ValidData_ShouldCreateSuccessfully() {
        String name = "User1";
        String email = "user1@gmail.com";
        int age = 30;

        when(userDAO.save(any(User.class))).thenReturn(user);

        User result = userService.createUser(name, email, age);

        assertEquals(user, result);
        verify(userDAO).save(any(User.class));
    }

    @Test
    void testCreateUser_InvalidName_ShouldThrowException() {
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.createUser("", "user1@gmail.com", 25));

        assertEquals("Name cannot be empty", exception.getMessage());
        verify(userDAO, never()).save(any(User.class));
    }

    @Test
    void testCreateUser_InvalidEmail_ShouldThrowException() {
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.createUser("User1", null, 25));

        assertEquals("Email cannot be empty", exception.getMessage());
        verify(userDAO, never()).save(any(User.class));
    }

    @Test
    void testCreateUser_InvalidAge_ShouldThrowException() {
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.createUser("User1", "user1@gmail.com", 0));

        assertEquals("Age must be positive", exception.getMessage());
        verify(userDAO, never()).save(any(User.class));
    }

    @Test
    void testFindUserById_ValidId_UserExists_ShouldReturnUser() {
        Long id = 1L;
        when(userDAO.findById(id)).thenReturn(Optional.of(user));

        Optional<User> result = userService.findUserById(id);

        assertTrue(result.isPresent());
        assertEquals(user, result.get());
        verify(userDAO).findById(id);
    }

    @Test
    void testFindUserById_UserNotFound_ShouldReturnEmpty() {
        Long id = 1L;
        when(userDAO.findById(id)).thenReturn(Optional.empty());

        Optional<User> result = userService.findUserById(id);

        assertFalse(result.isPresent());
        verify(userDAO).findById(id);
    }

    @Test
    void testFindUserById_InvalidId_ShouldThrowException() {
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.findUserById(null));

        assertEquals("Invalid user ID: null", exception.getMessage());
        verify(userDAO, never()).findById(any());
    }

    @Test
    void testFindAllUsers_ShouldReturnList() {
        List<User> users = List.of(user);
        when(userDAO.findAll()).thenReturn(users);

        List<User> result = userService.findAllUsers();

        assertEquals(users, result);
        verify(userDAO).findAll();
    }

    @Test
    void testUpdateUser_ValidData_ShouldUpdateSuccessfully() {
        Long id = 1L;
        User existingUser = new User("User1", "user1@gmail.com", 25);
        when(userDAO.findById(id)).thenReturn(Optional.of(existingUser));
        when(userDAO.update(existingUser)).thenReturn(existingUser);

        User result = userService.updateUser(id, "User2", "user2@gmail.com", 30);

        assertEquals("User2", result.getName());
        assertEquals("user2@gmail.com", result.getEmail());
        assertEquals(30, result.getAge());
        verify(userDAO).findById(id);
        verify(userDAO).update(existingUser);
    }

    @Test
    void testUpdateUser_UserNotFound_ShouldThrowException() {
        Long id = 1L;
        when(userDAO.findById(id)).thenReturn(Optional.empty());

        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.updateUser(id, "User2", null, null));

        assertEquals("User not found with ID: 1", exception.getMessage());
        verify(userDAO).findById(id);
        verify(userDAO, never()).update(any(User.class));
    }

    @Test
    void testUpdateUser_InvalidId_ShouldThrowException() {
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.updateUser(0L, "User2", null, null));

        assertEquals("Invalid user ID: 0", exception.getMessage());
        verify(userDAO, never()).findById(any());
    }

    @Test
    void testUpdateUser_InvalidAge_ShouldThrowException() {
        Long id = 1L;
        User existingUser = new User("User1", "user1@gmail.com", 25);
        when(userDAO.findById(id)).thenReturn(Optional.of(existingUser));

        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.updateUser(id, null, null, -5));

        assertEquals("Age must be positive", exception.getMessage());
        verify(userDAO).findById(id);
        verify(userDAO, never()).update(any(User.class));
    }

    @Test
    void testDeleteUser_ValidId_ShouldDeleteSuccessfully() {
        Long id = 1L;

        userService.deleteUser(id);

        verify(userDAO).delete(id);
    }

    @Test
    void testDeleteUser_InvalidId_ShouldThrowException() {
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.deleteUser(-1L));

        assertEquals("Invalid user ID: -1", exception.getMessage());
        verify(userDAO, never()).delete(any());
    }

    @Test
    void testFindUserByEmail_ValidEmail_UserExists_ShouldReturnUser() {
        String email = "user1@gmail.com";
        when(userDAO.findByEmail(email)).thenReturn(Optional.of(user));

        Optional<User> result = userService.findUserByEmail(email);

        assertTrue(result.isPresent());
        assertEquals(user, result.get());
        verify(userDAO).findByEmail(email);
    }

    @Test
    void testFindUserByEmail_InvalidEmail_ShouldThrowException() {
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.findUserByEmail(""));

        assertEquals("Email cannot be empty", exception.getMessage());
        verify(userDAO, never()).findByEmail(any());
    }

    @Test
    void testFindUsersByName_ValidName_ShouldReturnList() {
        String name = "User1";
        List<User> users = List.of(user);
        when(userDAO.findByName(name)).thenReturn(users);

        List<User> result = userService.findUsersByName(name);

        assertEquals(users, result);
        verify(userDAO).findByName(name);
    }

    @Test
    void testFindUsersByName_InvalidName_ShouldThrowException() {
        UserServiceException exception = assertThrows(UserServiceException.class,
                () -> userService.findUsersByName(null));

        assertEquals("Name cannot be empty", exception.getMessage());
        verify(userDAO, never()).findByName(any());
    }
}
