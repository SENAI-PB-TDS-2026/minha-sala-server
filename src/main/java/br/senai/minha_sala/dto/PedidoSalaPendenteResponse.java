package br.senai.minha_sala.dto;

import br.senai.minha_sala.model.StatusPedido;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Schema(description = "Pedido de sala pendente, com os dados completos da aula")
public record PedidoSalaPendenteResponse(
        @Schema(description = "ID gerado pelo servidor", example = "1")
        Long id,
        @Schema(description = "ID do lote, preenchido pelo servidor só nos pedidos criados em lote; null no pedido avulso",
                nullable = true)
        Long loteId,
        @Schema(description = "Aula do pedido, com turma, docente, data e horários")
        AulaResponse aula,
        @Schema(description = "Data do pedido: a informada pelo cliente ou, se omitida, a da aula", example = "2026-12-21")
        LocalDate data,
        @Schema(description = "Início: o informado pelo cliente ou, se omitido, o da aula", example = "13:30:00")
        LocalTime inicio,
        @Schema(description = "Fim: o informado pelo cliente ou, se omitido, o da aula", example = "17:30:00")
        LocalTime fim,
        @Schema(description = "Quem pediu a sala. Vem do cliente.", example = "Maria Souza")
        String solicitante,
        @Schema(description = "O que a aula precisa da sala. Vem do cliente.",
                example = "Laboratório com 30 computadores e projetor")
        String necessidade,
        @Schema(description = "Situação do pedido, controlada pelo servidor: nasce PENDENTE e muda ao aprovar ou recusar",
                example = "PENDENTE")
        StatusPedido status,
        @Schema(description = "Quando o pedido chegou: o informado pelo cliente ou, se omitido, igual a registradoEm",
                example = "2026-12-10T09:30:00")
        LocalDateTime recebidoEm,
        @Schema(description = "Quando o servidor registrou o pedido, no fuso da unidade. Preenchido pelo servidor.",
                example = "2026-12-10T10:02:15")
        LocalDateTime registradoEm,
        @Schema(description = "ID da regra de prazo usada na classificação. Preenchido pelo servidor.", example = "1")
        Long regraPrazoId,
        @Schema(description = "Limite para o pedido chegar, calculado pelo servidor a partir da data do pedido "
                + "e da regra de prazo", example = "2026-12-17T18:00:00")
        LocalDateTime prazoLimite,
        @Schema(description = "true quando recebidoEm é depois de prazoLimite. Calculado pelo servidor; "
                + "o pedido tardio é aceito do mesmo jeito.", example = "false")
        boolean tardio
) {}
