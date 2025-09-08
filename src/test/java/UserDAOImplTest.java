import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import ru.aston.project.dao.UserDAOImpl;
import ru.aston.project.entity.User;
import ru.aston.project.util.HibernateUtil;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UserDAOImplTest {

    private static final PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    private UserDAOImpl userDAO;

    @BeforeAll
    void setUp() {
        postgresContainer.start();

        System.setProperty("db.url", postgresContainer.getJdbcUrl());
        System.setProperty("db.username", postgresContainer.getUsername());
        System.setProperty("db.password", postgresContainer.getPassword());

        HibernateUtil.buildSessionFactory("hibernate-test.cfg.xml");

        userDAO = new UserDAOImpl();
    }

    @AfterAll
    void tearDown() {
        HibernateUtil.shutdown();
        postgresContainer.stop();
    }

    @Test
    void testSaveAndFindById() {
        User user = new User("User1", "user1@example.com", 30);
        userDAO.save(user);

        assertNotNull(user.getId(), "User ID should be generated");

        Optional<User> found = userDAO.findById(user.getId());
        assertTrue(found.isPresent(), "User should be found");

        User foundUser = found.get();
        assertEquals("User1", foundUser.getName());
        assertEquals("user1@example.com", foundUser.getEmail());
        assertEquals(30, foundUser.getAge());

        assertNotNull(foundUser.getCreatedAt());
        assertTrue(foundUser.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    void testUpdate() {
        User user = new User("User2", "user2@gmail.com", 40);
        userDAO.save(user);

        user.setName("User3");
        userDAO.update(user);

        Optional<User> found = userDAO.findById(user.getId());
        assertTrue(found.isPresent());
        assertEquals("User3", found.get().getName());
    }

    @Test
    void testDelete() {
        User user = new User("User4", "User4@gmail.com", 50);
        userDAO.save(user);

        userDAO.delete(user.getId());

        Optional<User> found = userDAO.findById(user.getId());
        assertFalse(found.isPresent(), "User should be deleted");
    }

    @Test
    void testFindByEmail() {
        User user = new User("User5", "user5@gmail.com", 25);
        userDAO.save(user);

        Optional<User> found = userDAO.findByEmail("user5@gmail.com");
        assertTrue(found.isPresent());
        assertEquals(user.getEmail(), found.get().getEmail());

        Optional<User> notFound = userDAO.findByEmail("notfound@gmail.com");
        assertFalse(notFound.isPresent());
    }

    @Test
    void testFindByName() {
        User user1 = new User("User6", "user6@gmail.com", 30);
        User user2 = new User("User7", "user7@gmail.com", 35);
        User user3 = new User("User8", "user8@gmail.com", 40);

        userDAO.save(user1);
        userDAO.save(user2);
        userDAO.save(user3);

        List<User> foundUsers = userDAO.findByName("User7");

        assertEquals(1, foundUsers.size());
        assertEquals("User7", foundUsers.get(0).getName());
        assertEquals("user7@gmail.com", foundUsers.get(0).getEmail());

        List<User> notFoundUsers = userDAO.findByName("NonExistentUser");
        assertEquals(0, notFoundUsers.size());
    }
}
