package cl.huertohogar.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI huertoHogarOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Huerto Hogar API")
                        .version("v1")
                        .description("API REST para catálogo, usuarios y compras de Huerto Hogar. "
                                + "Administrador gestiona; vendedor consulta productos y boletas; "
                                + "cliente compra y consulta sus propias boletas."))
                .servers(java.util.List.of(new Server().url("http://localhost:8080").description("Servidor local")))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP)
                                .scheme("bearer").bearerFormat("JWT")));
    }
}
