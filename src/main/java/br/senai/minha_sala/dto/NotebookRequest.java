package br.senai.minha_sala.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Dados para cadastrar um notebook")
public record NotebookRequest(
        @Schema(description = "Número de identificação do notebook, colado na etiqueta. Preenchido pelo cliente; "
                + "não pode repetir.", example = "12")
        @NotNull(message = "O número do notebook deve ser informado")
        @Positive(message = "O número do notebook deve ser maior que zero")
        Integer numero
) {
}
