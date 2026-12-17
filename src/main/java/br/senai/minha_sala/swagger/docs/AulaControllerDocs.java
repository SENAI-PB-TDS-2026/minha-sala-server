package br.senai.minha_sala.swagger.docs;

import br.senai.minha_sala.dto.AulaRequest;
import br.senai.minha_sala.dto.AulaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;

@Tag(name = "Aulas", description = "Cadastro e consulta de aulas")
public interface AulaControllerDocs {

    @Operation(summary = "Listar aulas")
    @ApiResponse(responseCode = "200", description = "Lista de aulas (pode ser vazia)")
    List<AulaResponse> listar();

    @Operation(summary = "Buscar aula por ID")
    @ApiResponse(responseCode = "200", description = "Aula encontrada")
    @ApiResponse(responseCode = "404", description = "Aula não encontrada", content = @Content)
    AulaResponse buscarPorId(@Parameter(description = "ID da aula", example = "1") Long id);

    @Operation(summary = "Cadastrar aula", description = "A turma deve existir e o horário de fim deve ser posterior ao início. O ID gerado é retornado em Location.")
    @ApiResponse(responseCode = "201", description = "Aula cadastrada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos ou horário inconsistente", content = @Content)
    @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    ResponseEntity<AulaResponse> criar(AulaRequest dados);
}
