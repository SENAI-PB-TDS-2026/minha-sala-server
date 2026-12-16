package br.senai.minha_sala.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Schema(description = "Dados para criar um pedido de sala avulso. Todos os campos são preenchidos pelo cliente.")
public record PedidoSalaRequest(
        @Schema(description = "ID da aula que precisa de sala", example = "1")
        @NotNull(message = "A aula deve ser informada")
        @Positive(message = "O ID da aula deve ser positivo")
        Long aulaId,

        @Schema(description = "Data do pedido. Opcional: sem ela, vale a data da aula. O prazo é calculado por esta data.",
                example = "2026-12-21")
        LocalDate data,
        @Schema(description = "Horário de início. Opcional, mas deve vir junto com fim; sem os dois, valem os da aula.",
                example = "13:30:00")
        LocalTime inicio,
        @Schema(description = "Horário de fim, posterior ao início. Opcional, mas deve vir junto com inicio.",
                example = "17:30:00")
        LocalTime fim,

        @Schema(description = "Quem pediu a sala (até 255 caracteres)", example = "Maria Souza")
        @NotBlank(message = "O solicitante deve ser informado")
        @Size(max = 255, message = "O solicitante deve ter no máximo 255 caracteres")
        String solicitante,

        @Schema(description = "O que a aula precisa da sala (até 1000 caracteres)",
                example = "Laboratório com 30 computadores e projetor")
        @NotBlank(message = "A necessidade de sala deve ser informada")
        @Size(max = 1000, message = "A necessidade deve ter no máximo 1000 caracteres")
        String necessidade,

        /** Quando a mensagem foi recebida. Opcional: sem ele, vale o momento do registro. */
        @Schema(description = "Quando o e-mail ou a mensagem com o pedido chegou, no fuso da unidade. Opcional: sem ele, "
                + "vale o momento em que o servidor registra o pedido. Não pode estar no futuro.",
                example = "2026-12-10T09:30:00")
        @PastOrPresent(message = "O recebimento da mensagem não pode estar no futuro")
        LocalDateTime recebidoEm
) {
    public PedidoSalaRequest {
        if (solicitante != null) solicitante = solicitante.strip();
        if (necessidade != null) necessidade = necessidade.strip();
    }

    @Schema(hidden = true)
    @AssertTrue(message = "Os horários de início e fim devem ser informados em conjunto")
    public boolean isIntervaloCompleto() {
        return (inicio == null) == (fim == null);
    }

    @Schema(hidden = true)
    @AssertTrue(message = "O horário de fim deve ser posterior ao horário de início")
    public boolean isFimPosteriorAoInicio() {
        return inicio == null || fim == null || fim.isAfter(inicio);
    }
}
