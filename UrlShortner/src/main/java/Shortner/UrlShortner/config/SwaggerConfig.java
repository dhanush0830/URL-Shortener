package Shortner.UrlShortner.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for API documentation using Springdoc OpenAPI / Swagger.
 * Defines global API metadata and configures support for JWT Bearer Token authorization
 * in the Swagger UI interface.
 */
@Configuration
public class SwaggerConfig {

    /**
     * Exposes the customized OpenAPI definition bean.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        
        return new OpenAPI()
                .info(new Info()
                        .title("Production URL Shortener API")
                        .version("1.0.0")
                        .description("REST API documentation for the Production-Ready URL Shortener Service. " +
                                "Contains endpoints for URL management, analytics collection, user management, and security authentication.")
                        .contact(new Contact()
                                .name("Backend Engineering Team")
                                .email("support@urlshortener.com")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your JWT Token to authenticate requests. Do not include 'Bearer ' prefix.")));
    }
}
