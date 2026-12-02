package com.employeemanagement.config;

import com.employeemanagement.entity.Department;
import com.employeemanagement.entity.Employee;
import com.employeemanagement.entity.User;
import com.employeemanagement.repository.DepartmentRepository;
import com.employeemanagement.repository.EmployeeRepository;
import com.employeemanagement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, DepartmentRepository departmentRepository, 
                          EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Create users
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .roles(java.util.Set.of("ADMIN", "USER"))
                    .enabled(true)
                    .build();
            userRepository.save(admin);
            System.out.println("Default admin user created: username=admin, password=admin123");
        }

        if (!userRepository.existsByUsername("user")) {
            User user = User.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .roles(java.util.Set.of("USER"))
                    .enabled(true)
                    .build();
            userRepository.save(user);
            System.out.println("Default user created: username=user, password=user123");
        }

        // Create departments
        Department engineering = null;
        if (!departmentRepository.existsByName("Engineering")) {
            engineering = Department.builder()
                    .name("Engineering")
                    .description("Software Engineering Department")
                    .build();
            engineering = departmentRepository.save(engineering);
            System.out.println("Default Engineering department created");
        } else {
            engineering = departmentRepository.findByName("Engineering").orElse(null);
        }

        Department hr = null;
        if (!departmentRepository.existsByName("HR")) {
            hr = Department.builder()
                    .name("HR")
                    .description("Human Resources Department")
                    .build();
            hr = departmentRepository.save(hr);
            System.out.println("Default HR department created");
        } else {
            hr = departmentRepository.findByName("HR").orElse(null);
        }

        // Create employees
        if (!employeeRepository.existsByEmail("john.doe@example.com")) {
            Employee emp1 = Employee.builder()
                    .firstName("John")
                    .lastName("Doe")
                    .email("john.doe@example.com")
                    .phone("123-456-7890")
                    .dateOfBirth(LocalDate.of(1990, 5, 15))
                    .position("Software Engineer")
                    .department(engineering)
                    .salary(75000.0)
                    .hireDate(LocalDate.of(2020, 1, 10))
                    .isActive(true)
                    .build();
            employeeRepository.save(emp1);
            System.out.println("Default employee created: John Doe (john.doe@example.com)");
        }

        if (!employeeRepository.existsByEmail("jane.smith@example.com")) {
            Employee emp2 = Employee.builder()
                    .firstName("Jane")
                    .lastName("Smith")
                    .email("jane.smith@example.com")
                    .phone("234-567-8901")
                    .dateOfBirth(LocalDate.of(1988, 8, 22))
                    .position("HR Manager")
                    .department(hr)
                    .salary(65000.0)
                    .hireDate(LocalDate.of(2019, 3, 15))
                    .isActive(true)
                    .build();
            employeeRepository.save(emp2);
            System.out.println("Default employee created: Jane Smith (jane.smith@example.com)");
        }

        System.out.println("Data initialization completed");
    }
}
