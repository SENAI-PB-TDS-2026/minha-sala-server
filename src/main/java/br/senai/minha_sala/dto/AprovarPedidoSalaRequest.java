package br.senai.minha_sala.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Sala em que o pedido será atendido")
public record AprovarPedidoSalaRequest(
        @Schema(description = "ID da sala que vai receber a aula. Preenchido pelo cliente.", example = "1")
        @NotNull(message = "A sala deve ser informada")
        @Positive(message = "O ID da sala deve ser positivo")
        Long salaId
) {}
