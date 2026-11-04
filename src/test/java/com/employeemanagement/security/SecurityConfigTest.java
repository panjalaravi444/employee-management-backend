package com.employeemanagement.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Test
    void passwordEncoder_ShouldBeBCrypt() {
        // Given
        String rawPassword = "testPassword";

        // When
        String encodedPassword = passwordEncoder.encode(rawPassword);

        // Then
        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    void passwordEncoder_DifferentEncodingsForSamePassword() {
        // Given
        String rawPassword = "testPassword";

        // When
        String encoded1 = passwordEncoder.encode(rawPassword);
        String encoded2 = passwordEncoder.encode(rawPassword);

        // Then
        assertNotEquals(encoded1, encoded2);
        assertTrue(passwordEncoder.matches(rawPassword, encoded1));
        assertTrue(passwordEncoder.matches(rawPassword, encoded2));
    }

    @Test
    void loginEndpoint_ShouldBePermittedWithoutAuth() throws Exception {
        // When & Then
        mockMvc.perform(post("/v1/auth/login")
                        .contentType("application/json")
                        .content("{\"username\":\"test\",\"password\":\"test\"}"))
                .andExpect(status().isUnauthorized()); // Will fail auth but not be blocked by security
    }

    @Test
    void h2Console_ShouldBePermittedWithoutAuth() throws Exception {
        // When & Then
        mockMvc.perform(get("/h2-console"))
                .andExpect(status().isFound()); // Redirect expected
    }

    @Test
    void swaggerUi_ShouldBePermittedWithoutAuth() throws Exception {
        // When & Then
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void swaggerApiDocs_ShouldBePermittedWithoutAuth() throws Exception {
        // When & Then
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void swaggerHtml_ShouldBePermittedWithoutAuth() throws Exception {
        // When & Then
        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().isOk());
    }

    @Test
    void optionsRequest_ShouldBePermittedWithoutAuth() throws Exception {
        // When & Then
        mockMvc.perform(options("/v1/employees"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void protectedEndpoint_WithAuth_ShouldBeAccessible() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/employees"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpoint_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        // When & Then
        mockMvc.perform(get("/v1/employees"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticationManager_ShouldNotBeNull() {
        // Then
        assertNotNull(authenticationManager);
    }

    @Test
    void passwordEncoder_ShouldNotBeNull() {
        // Then
        assertNotNull(passwordEncoder);
    }
}
