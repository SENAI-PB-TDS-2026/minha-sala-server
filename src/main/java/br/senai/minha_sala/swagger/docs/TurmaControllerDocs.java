package br.senai.minha_sala.swagger.docs;

import br.senai.minha_sala.dto.AulaResponse;
import br.senai.minha_sala.dto.QuantidadeAlunosRequest;
import br.senai.minha_sala.dto.TurmaRequest;
import br.senai.minha_sala.dto.TurmaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;

@Tag(name = "Turmas", description = "Cadastro e consulta de turmas e suas aulas")
public interface TurmaControllerDocs {

    @Operation(summary = "Listar turmas")
    @ApiResponse(responseCode = "200", description = "Lista de turmas (pode ser vazia)")
    List<TurmaResponse> listar();

    @Operation(summary = "Buscar turma por ID")
    @ApiResponse(responseCode = "200", description = "Turma encontrada")
    @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    TurmaResponse buscarPorId(@Parameter(description = "ID da turma", example = "1") Long id);

    @Operation(summary = "Listar aulas da turma")
    @ApiResponse(responseCode = "200", description = "Aulas da turma (pode ser vazia)")
    List<AulaResponse> listarAulas(@Parameter(description = "ID da turma", example = "1") Long id);

    @Operation(summary = "Criar turma", description = "O ID é gerado pelo servidor e retornado no cabeçalho Location.")
    @ApiResponse(responseCode = "201", description = "Turma criada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    ResponseEntity<TurmaResponse> criar(TurmaRequest turma);

    @Operation(summary = "Atualizar turma")
    @ApiResponse(responseCode = "200", description = "Turma atualizada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    TurmaResponse atualizar(@Parameter(description = "ID da turma", example = "1") Long id, TurmaRequest turma);

    @Operation(summary = "Atualizar quantidade de alunos")
    @ApiResponse(responseCode = "200", description = "Quantidade de alunos atualizada")
    @ApiResponse(responseCode = "400", description = "Quantidade inválida", content = @Content)
    @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    TurmaResponse atualizarQuantidadeAlunos(@Parameter(description = "ID da turma", example = "1") Long id,
                                            QuantidadeAlunosRequest dados);

    @Operation(summary = "Excluir turma")
    @ApiResponse(responseCode = "204", description = "Turma excluída", content = @Content)
    @ApiResponse(responseCode = "404", description = "Turma não encontrada", content = @Content)
    ResponseEntity<Void> excluir(@Parameter(description = "ID da turma", example = "1") Long id);
}
