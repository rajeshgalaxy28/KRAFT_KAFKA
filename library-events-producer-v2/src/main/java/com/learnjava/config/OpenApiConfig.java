package com.learnjava.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.ExternalDocumentation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 3.0 Configuration for Swagger/SpringDoc.
 * Auto-generates API documentation accessible at:
 * - Swagger UI: http://localhost:8081/swagger-ui.html
 * - OpenAPI JSON: http://localhost:8081/v3/api-docs
 * - OpenAPI YAML: http://localhost:8081/v3/api-docs.yaml
 * 
 * Features:
 * - Full interactive Swagger UI for testing API endpoints
 * - Real-time API documentation
 * - Request/response examples
 * - Comprehensive error documentation
 * - Kafka integration details
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .addServersItem(new Server()
                        .url("http://localhost:8081")
                        .description("Local Development Server"))
                .addServersItem(new Server()
                        .url("http://localhost:8080")
                        .description("Alternative Local Server"))
                .info(new Info()
                        .title("Library Events Producer API")
                        .version("1.0.0")
                        .summary("REST API for managing library events with Kafka integration")
                        .description("REST API service for managing library events. " +
                                "This service publishes library events (CREATE/ADD or UPDATE) to Apache Kafka topics. " +
                                "\n\n### Key Features:\n" +
                                "- **Event Management**: Create and update library events with book information\n" +
                                "- **Kafka Integration**: Events are asynchronously published to Apache Kafka topics\n" +
                                "- **Event Types**: Support for ADD (create) and UPDATE operations\n" +
                                "- **Validation**: Comprehensive input validation with detailed error messages\n" +
                                "- **Async Processing**: Non-blocking event publishing for high throughput\n" +
                                "\n### Topics:\n" +
                                "- **library-events**: Main topic for library events\n" +
                                "- **library-events-dlq**: Dead Letter Queue for failed messages\n" +
                                "\n### Server Configuration:\n" +
                                "- **Port**: 8081\n" +
                                "- **Kafka Bootstrap**: localhost:9092")
                        .contact(new Contact()
                                .name("Development Team")
                                .email("dev@example.com")
                                .url("https://example.com/support"))
                        .license(new License()
                                .name("Proprietary License")
                                .url("https://example.com/license")))
                .externalDocs(new ExternalDocumentation()
                        .url("https://example.com/docs")
                        .description("API Documentation & Guides"));
    }
}
