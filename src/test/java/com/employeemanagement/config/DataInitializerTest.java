package com.employeemanagement.config;

import com.employeemanagement.entity.User;
import com.employeemanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DataInitializer dataInitializer;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(any(String.class))).thenReturn("encoded_password");
    }

    @Test
    void run_AdminUserNotExists_ShouldCreateAdminUser() {
        // Given
        when(userRepository.existsByUsername("admin")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        dataInitializer.run();

        // Then
        verify(userRepository).existsByUsername("admin");
        verify(passwordEncoder).encode("admin123");
        verify(userRepository).save(argThat(user ->
                user.getUsername().equals("admin") &&
                        user.getPassword().equals("encoded_password") &&
                        user.getRoles().contains("ADMIN") &&
                        user.getRoles().contains("USER") &&
                        user.getEnabled()
        ));
    }

    @Test
    void run_AdminUserExists_ShouldNotCreateAdminUser() {
        // Given
        when(userRepository.existsByUsername("admin")).thenReturn(true);

        // When
        dataInitializer.run();

        // Then
        verify(userRepository).existsByUsername("admin");
        verify(passwordEncoder, never()).encode("admin123");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void run_RegularUserNotExists_ShouldCreateRegularUser() {
        // Given
        when(userRepository.existsByUsername("admin")).thenReturn(true);
        when(userRepository.existsByUsername("user")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        dataInitializer.run();

        // Then
        verify(userRepository).existsByUsername("user");
        verify(passwordEncoder).encode("user123");
        verify(userRepository).save(argThat(user ->
                user.getUsername().equals("user") &&
                        user.getPassword().equals("encoded_password") &&
                        user.getRoles().contains("USER") &&
                        !user.getRoles().contains("ADMIN") &&
                        user.getEnabled()
        ));
    }

    @Test
    void run_RegularUserExists_ShouldNotCreateRegularUser() {
        // Given
        when(userRepository.existsByUsername("admin")).thenReturn(true);
        when(userRepository.existsByUsername("user")).thenReturn(true);

        // When
        dataInitializer.run();

        // Then
        verify(userRepository).existsByUsername("user");
        verify(passwordEncoder, never()).encode("user123");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void run_BothUsersNotExists_ShouldCreateBothUsers() {
        // Given
        when(userRepository.existsByUsername("admin")).thenReturn(false);
        when(userRepository.existsByUsername("user")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        dataInitializer.run();

        // Then
        verify(passwordEncoder).encode("admin123");
        verify(passwordEncoder).encode("user123");
        verify(userRepository, times(2)).save(any(User.class));
    }

    @Test
    void run_BothUsersExist_ShouldNotCreateAnyUsers() {
        // Given
        when(userRepository.existsByUsername("admin")).thenReturn(true);
        when(userRepository.existsByUsername("user")).thenReturn(true);

        // When
        dataInitializer.run();

        // Then
        verify(passwordEncoder, never()).encode(any(String.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void run_WithEmptyArgs_ShouldExecuteSuccessfully() {
        // Given
        when(userRepository.existsByUsername("admin")).thenReturn(true);
        when(userRepository.existsByUsername("user")).thenReturn(true);

        // When
        dataInitializer.run(new String[]{});

        // Then
        verify(userRepository).existsByUsername("admin");
        verify(userRepository).existsByUsername("user");
    }

    @Test
    void run_WithArgs_ShouldExecuteSuccessfully() {
        // Given
        when(userRepository.existsByUsername("admin")).thenReturn(true);
        when(userRepository.existsByUsername("user")).thenReturn(true);

        // When
        dataInitializer.run("arg1", "arg2");

        // Then
        verify(userRepository).existsByUsername("admin");
        verify(userRepository).existsByUsername("user");
    }
}
