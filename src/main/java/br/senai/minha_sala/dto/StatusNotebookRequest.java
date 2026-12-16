package br.senai.minha_sala.dto;

import br.senai.minha_sala.model.StatusNotebook;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Novo status do notebook")
public record StatusNotebookRequest(
        @Schema(description = "Status desejado, escrito exatamente como na lista; outro valor retorna 400",
                example = "EM_MANUTENCAO")
        @NotNull(message = "O status do notebook deve ser informado")
        StatusNotebook status
) {
}
