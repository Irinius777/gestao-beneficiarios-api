package br.com.ekan.beneficiarios.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_BASIC = "basicAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Beneficiarios - Ekan")
                        .version("v1")
                        .description("API REST para gestao de beneficiarios de plano de saude e seus documentos")
                        .contact(new Contact()
                                .name("Everton")
                                .url("https://github.com/Irinius777")))
                .components(new Components().addSecuritySchemes(ESQUEMA_BASIC,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_BASIC));
    }
}
