# Swagger no minha-sala-server

O Swagger mostra todas as rotas da API em uma página web. Nela dá para ler o que cada rota faz e testá-la sem Postman nem curl. Quem gera a página é a biblioteca **springdoc-openapi**: ela lê os controllers e as anotações `@Operation`, `@Schema` etc. e monta a documentação sozinha.

## 1. Subir a API e abrir o Swagger

Você precisa do **JDK 25** instalado, com o `JAVA_HOME` apontando para ele. Não precisa de Docker.

Na raiz do repositório:

```powershell
.\mvnw.cmd spring-boot:run
```

Espere aparecer `Started MinhaSalaApplication` e abra:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Especificação em JSON (o que o Swagger lê): <http://localhost:8080/v3/api-docs>

Sem um arquivo `.env`, o banco é o **H2 em arquivo**, na pasta `data/` (`./data/minha-sala`). Os dados **continuam lá** quando você reinicia a API.

**Para começar do zero** (apagar os dados de teste): pare a API com `Ctrl+C` no terminal e apague a pasta `data/`. Na próxima subida, o Flyway cria as tabelas de novo, vazias, e os IDs voltam a começar em 1.

## 2. Testar uma rota

1. Clique na rota para abrir, por exemplo `POST /notebooks`.
2. Clique em **Try it out**.
3. Preencha os parâmetros e edite o corpo (*Request body*). O Swagger já sugere um corpo usando os `example` dos DTOs:
   ```json
   {"numero": 12}
   ```
4. Clique em **Execute**.

Embaixo aparece:

- **Curl**: o mesmo pedido em formato de comando, que dá para copiar.
- **Request URL**: a URL que foi chamada.
- **Server response → Code**: o código HTTP. Esse é o resultado que importa.
- **Response body**: o JSON que voltou.

### Como ler o código HTTP

| Código | Significado neste projeto |
| --- | --- |
| 200 OK | Deu certo e voltou o recurso (consultas, alterações, aprovar e recusar) |
| 201 Created | Criou o recurso; a URL dele vem no cabeçalho `Location` |
| 204 No Content | Excluiu; não vem corpo |
| 400 Bad Request | O corpo ou os parâmetros estão errados: campo obrigatório faltando, valor inválido, enum escrito errado |
| 404 Not Found | O ID da URL (ou do corpo) não existe |
| 409 Conflict | Os dados estão certos, mas a regra de negócio não deixa: número de notebook repetido, sala já ocupada, pedido que não está pendente |

### Como ler uma resposta de erro

Todo erro volta no mesmo formato. O campo `message` diz o motivo:

```json
{
  "timestamp": "2026-12-16T22:49:41.859Z",
  "status": 404,
  "error": "Not Found",
  "message": "Notebook não encontrado",
  "path": "/notebooks/9999"
}
```

Nos erros de validação (`@NotNull`, `@Positive`, `@NotBlank`...), cada campo recusado aparece na lista `errors`. Leia `field` e `defaultMessage`:

```json
"errors": [
  { "field": "numero", "rejectedValue": 0, "defaultMessage": "O número do notebook deve ser maior que zero" }
]
```

Quem liga essas informações são estas linhas do `application.properties`:

```properties
spring.web.error.include-message=always
spring.web.error.include-binding-errors=always
```

Sem elas, o Spring esconde `message` e `errors`, e o erro só diz "Bad Request" ou "Not Found".

## 3. Documentar uma rota nova

Neste projeto, **as anotações do Swagger não ficam no controller**. Cada controller tem uma interface de documentação em `src/main/java/br/senai/minha_sala/swagger/docs/`, e o controller implementa essa interface. Assim o controller fica só com o código da rota e a interface fica só com a documentação.

```
swagger/docs/NotebookControllerDocs.java   ← @Tag, @Operation, @ApiResponse, @Parameter
controller/NotebookController.java         ← @GetMapping, @PathVariable, @Valid... (implements NotebookControllerDocs)
dto/NotebookRequest.java                   ← @Schema nos campos
```

A configuração geral (título, descrição e versão da API) fica em `config/OpenApiConfig.java`.

### Passo 1: criar a interface com `@Tag`

`@Tag` dá o nome do grupo em que as rotas aparecem no Swagger. Vai na interface, uma vez só:

```java
package br.senai.minha_sala.swagger.docs;

@Tag(name = "Notebooks", description = "Cadastro de notebooks e controle do status de cada unidade")
public interface NotebookControllerDocs {
    // um método para cada rota
}
```

Se o controller já tem uma interface (por exemplo `PedidoSalaControllerDocs`), só acrescente o método nela.

### Passo 2: copiar a assinatura da rota e anotar

Copie a assinatura do método do controller **sem** as anotações do Spring (`@GetMapping`, `@PathVariable`, `@RequestParam`, `@Valid`, `@RequestBody`) e acrescente as do Swagger:

```java
@Operation(summary = "Buscar notebook por ID")
@ApiResponse(responseCode = "200", description = "Notebook encontrado")
@ApiResponse(responseCode = "404", description = "Notebook não encontrado", content = @Content)
NotebookResponse buscarPorId(@Parameter(description = "ID do notebook", example = "1") Long id);
```

- `@Operation(summary, description)`: `summary` é o título curto que aparece na lista. `description` é o texto que aparece ao abrir a rota (opcional).
- `@ApiResponse(responseCode, description)`: um para cada código que a rota pode devolver. Para descobrir os códigos, leia o service: procure `ResponseStatusException(HttpStatus.XXX, ...)` e lembre que `@Valid` gera 400.
- `content = @Content` nos códigos de erro: sem isso, o Swagger mostra o formato de sucesso (ex.: `NotebookResponse`) também na resposta de erro, o que está errado.
- `@Parameter(description, example)`: para os parâmetros de URL (`@PathVariable`) e de consulta (`@RequestParam`). O corpo (`@RequestBody`) não precisa de `@Parameter`; ele é documentado pelo `@Schema` do DTO.

Exemplo com `@RequestParam` opcional:

```java
@Operation(summary = "Listar notebooks",
        description = "Retorna os notebooks cadastrados. Com o parâmetro status, retorna só os desse status.")
@ApiResponse(responseCode = "200", description = "Lista de notebooks (pode ser vazia)")
@ApiResponse(responseCode = "400", description = "Status inexistente no filtro", content = @Content)
List<NotebookResponse> listar(
        @Parameter(description = "Filtra pelo status. Sem ele, lista todos.", example = "OPERACIONAL")
        StatusNotebook status);
```

### Passo 3: ligar o controller à interface

No controller, acrescente `implements` e `@Override` em cada método documentado:

```java
@RestController
@RequestMapping("/notebooks")
public class NotebookController implements NotebookControllerDocs {

    @Override
    @GetMapping("/{id}")
    public NotebookResponse buscarPorId(@PathVariable Long id) {
        return notebookService.buscarPorId(id);
    }
}
```

O `@Override` serve de conferência: se a assinatura da interface estiver diferente da do controller, o projeto **não compila**. Assim a documentação nunca fica apontando para um método que não existe.

### Passo 4: `@Schema` nos campos do DTO

Nos records de `dto/`, coloque `@Schema(description, example)` em cada campo. Diga também **quem preenche** o campo: o cliente (vem no corpo) ou o servidor (calculado pela API).

```java
@Schema(description = "Dados para cadastrar um notebook")
public record NotebookRequest(
        @Schema(description = "Número de identificação do notebook, colado na etiqueta. Preenchido pelo cliente; "
                + "não pode repetir.", example = "12")
        @NotNull(message = "O número do notebook deve ser informado")
        @Positive(message = "O número do notebook deve ser maior que zero")
        Integer numero
) {
}
```

O `example` vira o corpo sugerido no **Try it out**, então ele precisa ser um valor que a API aceita.

Se o DTO tiver métodos de validação como `@AssertTrue public boolean isFimPosteriorAoInicio()`, marque-os com `@Schema(hidden = true)`. Senão o Swagger acha que são campos e mostra um `fimPosteriorAoInicio` no corpo.

### Passo 5: conferir

1. `.\mvnw.cmd compile` precisa passar.
2. Suba a API, abra o Swagger e veja se a rota aparece no grupo certo, com título, descrição e os códigos.
3. Execute a rota com dados válidos e com dados errados. O código obtido tem que bater com o `@ApiResponse` que você escreveu.

## 4. Erros comuns

| Problema | Causa e solução |
| --- | --- |
| A API não sobe depois de adicionar o springdoc, ou `/swagger-ui.html` dá 404 | Versão errada. A linha **2.x** do springdoc só funciona com Spring Boot 3. Este projeto usa Spring Boot 4, então use a **3.x** (`3.2.1` no `pom.xml`). |
| `invalid target release: 25` ou `release version 25 not supported` | O Maven está usando outro Java. Instale o JDK 25 e aponte o `JAVA_HOME` para ele; confira com `java -version`. |
| `Port 8080 was already in use` | Outra API (ou outra cópia desta) está rodando. Feche-a ou suba em outra porta: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` e abra `http://localhost:8081/swagger-ui.html`. |
| Try it out devolve 400 com o corpo sugerido pelo próprio Swagger | O `example` do `@Schema` tem um valor que a API recusa: enum escrito errado (`"MANUTENCAO"` em vez de `"EM_MANUTENCAO"`), data no futuro em `recebidoEm`, número zero ou negativo. Corrija o `example`. |
| A resposta de erro não traz `message` | Faltam as propriedades `spring.web.error.*` no `application.properties`. Atenção: em material antigo aparece `server.error.include-message`, que **não funciona mais** no Spring Boot 4. |
| O IDE marca as anotações do Swagger em vermelho, mas o Maven compila | O IDE não recarregou o `pom.xml`. Recarregue o projeto Maven (no VS Code: *Java: Clean Java Language Server Workspace* ou o aviso "build file changed → reload"). |
| A rota aparece num grupo com nome tipo `sala-controller` | O controller ainda não implementa uma interface com `@Tag`. |
