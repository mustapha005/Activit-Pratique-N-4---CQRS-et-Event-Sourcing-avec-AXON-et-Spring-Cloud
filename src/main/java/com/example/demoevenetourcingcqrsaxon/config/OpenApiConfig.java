package com.example.demoevenetourcingcqrsaxon.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI accountOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("CQRS et Event Sourcing - MUSTAPHA AARAB")
                .version("1.0")
                .description("Activité Pratique N°4 : gestion de comptes avec Spring Boot et Axon. "
                        + "Adaptation du projet d'Aya Agrigah ; voir ATTRIBUTION.md.")
                .contact(new Contact()
                        .name("MUSTAPHA AARAB")
                        .url("https://github.com/mustapha005")));
    }
}
