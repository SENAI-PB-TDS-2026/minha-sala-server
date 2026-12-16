package br.senai.minha_sala.swagger.docs;

import br.senai.minha_sala.dto.NotebookRequest;
import br.senai.minha_sala.dto.NotebookResponse;
import br.senai.minha_sala.dto.StatusNotebookRequest;
import br.senai.minha_sala.model.StatusNotebook;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;

/**
 * Documentação Swagger das rotas de {@code /notebooks}.
 * O {@code NotebookController} implementa esta interface; as rotas e a lógica continuam no controller.
 */
@Tag(name = "Notebooks", description = "Cadastro de notebooks e controle do status de cada unidade")
public interface NotebookControllerDocs {

    @Operation(summary = "Listar notebooks",
            description = "Retorna os notebooks cadastrados. Com o parâmetro status, retorna só os desse status.")
    @ApiResponse(responseCode = "200", description = "Lista de notebooks (pode ser vazia)")
    @ApiResponse(responseCode = "400", description = "Status inexistente no filtro", content = @Content)
    List<NotebookResponse> listar(
            @Parameter(description = "Filtra pelo status. Sem ele, lista todos.", example = "OPERACIONAL")
            StatusNotebook status);

    @Operation(summary = "Buscar notebook por ID")
    @ApiResponse(responseCode = "200", description = "Notebook encontrado")
    @ApiResponse(responseCode = "404", description = "Notebook não encontrado", content = @Content)
    NotebookResponse buscarPorId(@Parameter(description = "ID do notebook", example = "1") Long id);

    @Operation(summary = "Cadastrar notebook",
            description = "Cadastra o notebook com status OPERACIONAL e devolve a URL dele no cabeçalho Location.")
    @ApiResponse(responseCode = "201", description = "Notebook cadastrado")
    @ApiResponse(responseCode = "400", description = "Número ausente, zero ou negativo", content = @Content)
    @ApiResponse(responseCode = "409", description = "Já existe um notebook com esse número", content = @Content)
    ResponseEntity<NotebookResponse> criar(NotebookRequest notebook);

    @Operation(summary = "Alterar status do notebook",
            description = "Troca o status do notebook: OPERACIONAL, EM_MANUTENCAO ou BAIXADO.")
    @ApiResponse(responseCode = "200", description = "Status alterado")
    @ApiResponse(responseCode = "400", description = "Status ausente ou inexistente", content = @Content)
    @ApiResponse(responseCode = "404", description = "Notebook não encontrado", content = @Content)
    NotebookResponse atualizarStatus(@Parameter(description = "ID do notebook", example = "1") Long id,
                                     StatusNotebookRequest dados);
}
