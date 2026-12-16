package br.senai.minha_sala.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração geral da documentação OpenAPI (Swagger UI em /swagger-ui.html).
 * A documentação de cada rota fica nas interfaces do pacote {@code swagger.docs}.
 */
@Configuration
public class OpenApiConfig {

    /** Título, descrição e versão exibidos no topo do Swagger UI. */
    @Bean
    public OpenAPI minhaSalaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Minha Sala API")
                        .description("API do SENAI para gestão de salas, turmas, aulas, notebooks e pedidos de sala.")
                        .version("0.0.1"));
    }
}
