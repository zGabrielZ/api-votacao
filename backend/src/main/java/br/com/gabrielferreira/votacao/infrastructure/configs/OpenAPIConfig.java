package br.com.gabrielferreira.votacao.infrastructure.configs;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.tags.Tag;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI openAPI() {
        Info info = new Info()
                .title("Voting API")
                .version("1.0")
                .contact(contact())
                .description("Voting API for managing voting processes")
                .license(license());

        return new OpenAPI()
                .info(info);
    }

    @Bean
    public OpenApiCustomizer orderedTags() {
        return openApi -> openApi.setTags(List.of(
                new Tag().name("Associates").description("Associate management endpoints"),
                new Tag().name("Roles").description("Role lookup endpoints"),
                new Tag().name("Associates Roles").description("Associate role management endpoints"),
                new Tag().name("Agendas").description("Agenda management endpoints"),
                new Tag().name("Voting Sessions").description("Voting session management endpoints"),
                new Tag().name("Votes").description("Vote management endpoints")
        ));
    }

    private Contact contact() {
        Contact contact = new Contact();
        contact.setName("Gabriel Ferreira");
        contact.setEmail("ferreiragabriel2612@gmail.com");
        contact.setUrl("https://github.com/zGabrielZ");
        return contact;
    }

    private License license() {
        License license = new License();
        license.setName("API Voting license");
        return license;
    }
}
