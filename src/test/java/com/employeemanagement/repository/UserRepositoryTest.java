package com.employeemanagement.repository;

import com.employeemanagement.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setUsername("admin");
        user.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH");
        user.setRoles(Set.of("ADMIN"));
    }

    @Test
    void findByUsername_Found() {
        // Given
        entityManager.persist(user);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByUsername("admin");

        // Then
        assertTrue(found.isPresent());
        assertEquals("admin", found.get().getUsername());
        assertTrue(found.get().getRoles().contains("ADMIN"));
    }

    @Test
    void findByUsername_NotFound() {
        // When
        Optional<User> found = userRepository.findByUsername("nonexistent");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    void existsByUsername_True() {
        // Given
        entityManager.persist(user);
        entityManager.flush();

        // When
        boolean exists = userRepository.existsByUsername("admin");

        // Then
        assertTrue(exists);
    }

    @Test
    void existsByUsername_False() {
        // When
        boolean exists = userRepository.existsByUsername("nonexistent");

        // Then
        assertFalse(exists);
    }

    @Test
    void save_User() {
        // When
        User saved = userRepository.save(user);

        // Then
        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertEquals("admin", saved.getUsername());
        assertTrue(saved.getRoles().contains("ADMIN"));
    }

    @Test
    void delete_User() {
        // Given
        User saved = entityManager.persist(user);
        entityManager.flush();

        // When
        userRepository.delete(saved);
        Optional<User> found = userRepository.findById(saved.getId());

        // Then
        assertFalse(found.isPresent());
    }
}
