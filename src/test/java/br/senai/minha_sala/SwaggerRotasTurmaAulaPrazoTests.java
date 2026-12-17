package br.senai.minha_sala;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:swagger-turma-aula-prazo-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SwaggerRotasTurmaAulaPrazoTests {
    private static final Pattern ID = Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)");

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void publicaDocumentacaoSwaggerEExecutaRotasDeTurmaEAula() throws Exception {
        var docs = request("GET", "/v3/api-docs", null);
        assertThat(docs.statusCode()).isEqualTo(200);
        assertThat(docs.body()).contains("/turmas", "/turmas/{id}", "/turmas/{id}/aulas",
                "/turmas/{id}/quantidade-alunos", "/aulas", "/aulas/{id}",
                "/prazo-pedidos-sala", "/prazo-pedidos-sala/historico",
                "Turmas", "Aulas", "Prazo dos pedidos");

        var turma = request("POST", "/turmas",
                "{\"nome\":\"Turma Swagger\",\"curso\":\"Desenvolvimento\",\"quantidadeAlunos\":25}");
        assertThat(turma.statusCode()).isEqualTo(201);
        long turmaId = id(turma.body());
        assertThat(request("GET", "/turmas/" + turmaId, null).statusCode()).isEqualTo(200);

        var aula = request("POST", "/aulas", "{\"turmaId\":" + turmaId
                + ",\"docente\":\"Ana Souza\",\"data\":\"2026-12-10\",\"inicio\":\"08:00\",\"fim\":\"09:30\"}");
        assertThat(aula.statusCode()).isEqualTo(201);
        assertThat(request("GET", "/aulas/" + id(aula.body()), null).statusCode()).isEqualTo(200);
        assertThat(request("GET", "/turmas/" + turmaId + "/aulas", null).body()).contains("Ana Souza");
        assertThat(request("POST", "/aulas", "{\"turmaId\":999999,\"docente\":\"Ana\","
                + "\"data\":\"2026-12-10\",\"inicio\":\"08:00\",\"fim\":\"09:30\"}").statusCode()).isEqualTo(404);

        var prazo = request("GET", "/prazo-pedidos-sala", null);
        assertThat(prazo.statusCode()).isEqualTo(200);
        assertThat(prazo.body()).contains("diaSemana", "horarioLimite", "fuso");
    }

    private long id(String json) {
        Matcher matcher = ID.matcher(json);
        assertThat(matcher.find()).as("ID na resposta: %s", json).isTrue();
        return Long.parseLong(matcher.group(1));
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body))
                .build(), HttpResponse.BodyHandlers.ofString());
    }
}
