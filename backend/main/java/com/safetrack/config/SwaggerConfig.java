package com.safetrack.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                        new Server().url("/api").description("Local Development Server")))
                .addSecurityItem(new SecurityRequirement()
                        .addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT Bearer token. Example: Bearer <your-token>")));
    }

    private Info apiInfo() {
        return new Info()
                .title("SafeTrack – Incident Reporting API")
                .description("REST API for the SafeTrack Incident Reporting and Safety Observation System.\n\n" +
                        "**Roles:** `ROLE_ADMIN` | `ROLE_SAFETY_OFFICER` | `ROLE_EMPLOYEE`\n\n" +
                        "**Auth:** Log in via `POST /auth/login`, copy the `accessToken`, " +
                        "then click **Authorize** and paste `Bearer <token>`.")
                .version("1.0.0")
                .contact(new Contact()
                        .name("SafeTrack Team")
                        .email("support@safetrack.com")
                        .url("https://safetrack.com"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));
    }
}
