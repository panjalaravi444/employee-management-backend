package com.employeemanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "server.port=8080",
        "server.servlet.context-path=/api"
})
class ConfigTest {

    @Autowired(required = false)
    private CorsConfig corsConfig;

    @Autowired(required = false)
    private OpenApiConfig openApiConfig;

    @Autowired(required = false)
    private OpenAPI openAPI;

    @Test
    void corsConfig_ShouldBeLoaded() {
        // Then
        assertNotNull(corsConfig);
    }

    @Test
    void openApiConfig_ShouldBeLoaded() {
        // Then
        assertNotNull(openApiConfig);
    }

    @Test
    void openAPI_ShouldBeConfigured() {
        // Then
        assertNotNull(openAPI);
        assertNotNull(openAPI.getInfo());
        assertNotNull(openAPI.getServers());
        assertNotNull(openAPI.getComponents());
    }

    @Test
    void openAPI_Info_ShouldBeCorrect() {
        // Given
        Info info = openAPI.getInfo();

        // Then
        assertEquals("Employee Management API", info.getTitle());
        assertEquals("1.0.0", info.getVersion());
        assertNotNull(info.getDescription());
        assertNotNull(info.getContact());
        assertNotNull(info.getLicense());
    }

    @Test
    void openAPI_Servers_ShouldContainDevAndProd() {
        // Given
        List<Server> servers = openAPI.getServers();

        // Then
        assertNotNull(servers);
        assertEquals(2, servers.size());
        assertTrue(servers.stream().anyMatch(s -> s.getUrl().contains("localhost")));
        assertTrue(servers.stream().anyMatch(s -> s.getUrl().contains("api.company.com")));
    }

    @Test
    void openAPI_SecurityScheme_ShouldBeConfigured() {
        // Given
        SecurityScheme securityScheme = openAPI.getComponents()
                .getSecuritySchemes()
                .get("Bearer Authentication");

        // Then
        assertNotNull(securityScheme);
        assertEquals(SecurityScheme.Type.HTTP, securityScheme.getType());
        assertEquals("bearer", securityScheme.getScheme());
        assertEquals("JWT", securityScheme.getBearerFormat());
    }

    @Test
    void openAPI_SecurityRequirement_ShouldBeConfigured() {
        // Then
        assertNotNull(openAPI.getSecurity());
        assertFalse(openAPI.getSecurity().isEmpty());
    }
}
