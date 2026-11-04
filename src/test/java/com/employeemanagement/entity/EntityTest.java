package com.employeemanagement.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EntityTest {

    // Department Tests
    @Test
    void department_Builder_ShouldCreateDepartment() {
        // When
        Department department = Department.builder()
                .id(1L)
                .name("Engineering")
                .description("Software Engineering Department")
                .employees(List.of())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Then
        assertNotNull(department);
        assertEquals(1L, department.getId());
        assertEquals("Engineering", department.getName());
        assertEquals("Software Engineering Department", department.getDescription());
        assertNotNull(department.getEmployees());
        assertNotNull(department.getCreatedAt());
        assertNotNull(department.getUpdatedAt());
    }

    @Test
    void department_NoArgsConstructor_ShouldCreateDepartment() {
        // When
        Department department = new Department();

        // Then
        assertNotNull(department);
        assertNull(department.getId());
        assertNull(department.getName());
        assertNull(department.getDescription());
        assertNull(department.getEmployees());
    }

    @Test
    void department_AllArgsConstructor_ShouldCreateDepartment() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        Department department = new Department(
                1L,
                "Engineering",
                "Description",
                List.of(),
                now,
                now
        );

        // Then
        assertEquals(1L, department.getId());
        assertEquals("Engineering", department.getName());
        assertEquals("Description", department.getDescription());
        assertEquals(now, department.getCreatedAt());
        assertEquals(now, department.getUpdatedAt());
    }

    @Test
    void department_Setters_ShouldSetValues() {
        // Given
        Department department = new Department();

        // When
        department.setId(1L);
        department.setName("HR");
        department.setDescription("Human Resources");
        department.setEmployees(List.of());

        // Then
        assertEquals(1L, department.getId());
        assertEquals("HR", department.getName());
        assertEquals("Human Resources", department.getDescription());
        assertNotNull(department.getEmployees());
    }

    @Test
    void department_EqualsAndHashCode_ShouldWork() {
        // Given
        Department dept1 = Department.builder().id(1L).name("Engineering").build();
        Department dept2 = Department.builder().id(1L).name("Engineering").build();

        // Then
        assertEquals(dept1, dept2);
        assertEquals(dept1.hashCode(), dept2.hashCode());
    }

    // Employee Tests
    @Test
    void employee_Builder_ShouldCreateEmployee() {
        // Given
        Department department = Department.builder().id(1L).name("Engineering").build();

        // When
        Employee employee = Employee.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("1234567890")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .position("Developer")
                .department(department)
                .salary(50000.0)
                .hireDate(LocalDate.now())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Then
        assertNotNull(employee);
        assertEquals(1L, employee.getId());
        assertEquals("John", employee.getFirstName());
        assertEquals("Doe", employee.getLastName());
        assertEquals("john.doe@example.com", employee.getEmail());
        assertEquals("1234567890", employee.getPhone());
        assertEquals(LocalDate.of(1990, 1, 1), employee.getDateOfBirth());
        assertEquals("Developer", employee.getPosition());
        assertEquals(department, employee.getDepartment());
        assertEquals(50000.0, employee.getSalary());
        assertTrue(employee.getIsActive());
        assertNotNull(employee.getCreatedAt());
        assertNotNull(employee.getUpdatedAt());
    }

    @Test
    void employee_NoArgsConstructor_ShouldCreateEmployee() {
        // When
        Employee employee = new Employee();

        // Then
        assertNotNull(employee);
        assertNull(employee.getId());
        assertNull(employee.getFirstName());
        assertNull(employee.getLastName());
        assertNull(employee.getEmail());
    }

    @Test
    void employee_AllArgsConstructor_ShouldCreateEmployee() {
        // Given
        Department department = Department.builder().id(1L).build();
        LocalDateTime now = LocalDateTime.now();

        // When
        Employee employee = new Employee(
                1L,
                "John",
                "Doe",
                "john.doe@example.com",
                "1234567890",
                LocalDate.of(1990, 1, 1),
                "Developer",
                department,
                50000.0,
                LocalDate.now(),
                true,
                now,
                now
        );

        // Then
        assertEquals(1L, employee.getId());
        assertEquals("John", employee.getFirstName());
        assertEquals(department, employee.getDepartment());
    }

    @Test
    void employee_Setters_ShouldSetValues() {
        // Given
        Employee employee = new Employee();
        Department department = Department.builder().id(1L).build();

        // When
        employee.setId(1L);
        employee.setFirstName("Jane");
        employee.setLastName("Smith");
        employee.setEmail("jane.smith@example.com");
        employee.setPhone("9876543210");
        employee.setDateOfBirth(LocalDate.of(1995, 5, 15));
        employee.setPosition("Manager");
        employee.setDepartment(department);
        employee.setSalary(60000.0);
        employee.setHireDate(LocalDate.now());
        employee.setIsActive(false);

        // Then
        assertEquals(1L, employee.getId());
        assertEquals("Jane", employee.getFirstName());
        assertEquals("Smith", employee.getLastName());
        assertEquals("jane.smith@example.com", employee.getEmail());
        assertEquals("9876543210", employee.getPhone());
        assertEquals(LocalDate.of(1995, 5, 15), employee.getDateOfBirth());
        assertEquals("Manager", employee.getPosition());
        assertEquals(department, employee.getDepartment());
        assertEquals(60000.0, employee.getSalary());
        assertFalse(employee.getIsActive());
    }

    @Test
    void employee_EqualsAndHashCode_ShouldWork() {
        // Given
        Department dept = Department.builder().id(1L).build();
        Employee emp1 = Employee.builder().id(1L).firstName("John").department(dept).build();
        Employee emp2 = Employee.builder().id(1L).firstName("John").department(dept).build();

        // Then
        assertEquals(emp1, emp2);
        assertEquals(emp1.hashCode(), emp2.hashCode());
    }

    // User Tests
    @Test
    void user_Builder_ShouldCreateUser() {
        // When
        User user = User.builder()
                .id(1L)
                .username("admin")
                .password("encoded_password")
                .roles(Set.of("ADMIN", "USER"))
                .enabled(true)
                .build();

        // Then
        assertNotNull(user);
        assertEquals(1L, user.getId());
        assertEquals("admin", user.getUsername());
        assertEquals("encoded_password", user.getPassword());
        assertTrue(user.getRoles().contains("ADMIN"));
        assertTrue(user.getRoles().contains("USER"));
        assertTrue(user.getEnabled());
    }

    @Test
    void user_NoArgsConstructor_ShouldCreateUser() {
        // When
        User user = new User();

        // Then
        assertNotNull(user);
        assertNull(user.getId());
        assertNull(user.getUsername());
        assertNull(user.getPassword());
        assertNotNull(user.getRoles());
    }

    @Test
    void user_AllArgsConstructor_ShouldCreateUser() {
        // When
        User user = new User(1L, "admin", "password", Set.of("ADMIN"), true);

        // Then
        assertEquals(1L, user.getId());
        assertEquals("admin", user.getUsername());
        assertEquals("password", user.getPassword());
        assertTrue(user.getRoles().contains("ADMIN"));
        assertTrue(user.getEnabled());
    }

    @Test
    void user_Setters_ShouldSetValues() {
        // Given
        User user = new User();

        // When
        user.setId(1L);
        user.setUsername("user");
        user.setPassword("password123");
        user.setRoles(Set.of("USER"));
        user.setEnabled(false);

        // Then
        assertEquals(1L, user.getId());
        assertEquals("user", user.getUsername());
        assertEquals("password123", user.getPassword());
        assertTrue(user.getRoles().contains("USER"));
        assertFalse(user.getEnabled());
    }

    @Test
    void user_GetAuthorities_ShouldReturnGrantedAuthorities() {
        // Given
        User user = User.builder()
                .username("admin")
                .roles(Set.of("ADMIN", "USER"))
                .build();

        // When
        var authorities = user.getAuthorities();

        // Then
        assertNotNull(authorities);
        assertEquals(2, authorities.size());
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void user_GetAuthorities_EmptyRoles_ShouldReturnEmptyList() {
        // Given
        User user = User.builder()
                .username("user")
                .roles(Set.of())
                .build();

        // When
        var authorities = user.getAuthorities();

        // Then
        assertNotNull(authorities);
        assertTrue(authorities.isEmpty());
    }

    @Test
    void user_IsAccountNonExpired_ShouldReturnTrue() {
        // Given
        User user = User.builder().build();

        // When
        boolean result = user.isAccountNonExpired();

        // Then
        assertTrue(result);
    }

    @Test
    void user_IsAccountNonLocked_ShouldReturnTrue() {
        // Given
        User user = User.builder().build();

        // When
        boolean result = user.isAccountNonLocked();

        // Then
        assertTrue(result);
    }

    @Test
    void user_IsCredentialsNonExpired_ShouldReturnTrue() {
        // Given
        User user = User.builder().build();

        // When
        boolean result = user.isCredentialsNonExpired();

        // Then
        assertTrue(result);
    }

    @Test
    void user_IsEnabled_ShouldReturnEnabledValue() {
        // Given
        User user1 = User.builder().enabled(true).build();
        User user2 = User.builder().enabled(false).build();

        // When
        boolean result1 = user1.isEnabled();
        boolean result2 = user2.isEnabled();

        // Then
        assertTrue(result1);
        assertFalse(result2);
    }

    @Test
    void user_EqualsAndHashCode_ShouldWork() {
        // Given
        User user1 = User.builder().id(1L).username("admin").build();
        User user2 = User.builder().id(1L).username("admin").build();

        // Then
        assertEquals(user1, user2);
        assertEquals(user1.hashCode(), user2.hashCode());
    }
}
