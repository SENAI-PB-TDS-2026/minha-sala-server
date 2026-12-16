package br.senai.minha_sala.dto;

import br.senai.minha_sala.model.StatusNotebook;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Notebook cadastrado")
public record NotebookResponse(
        @Schema(description = "ID gerado pelo servidor", example = "1")
        Long id,
        @Schema(description = "Número de identificação informado no cadastro", example = "12")
        Integer numero,
        @Schema(description = "Situação atual. Todo notebook novo começa OPERACIONAL.", example = "OPERACIONAL")
        StatusNotebook status
) {
}
