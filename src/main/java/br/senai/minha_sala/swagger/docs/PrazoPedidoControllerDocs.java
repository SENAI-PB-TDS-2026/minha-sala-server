package br.senai.minha_sala.swagger.docs;

import br.senai.minha_sala.dto.RegraPrazoPedidoRequest;
import br.senai.minha_sala.dto.RegraPrazoPedidoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;

@Tag(name = "Prazo dos pedidos", description = "Configuração do prazo semanal para envio de pedidos de sala")
public interface PrazoPedidoControllerDocs {

    @Operation(summary = "Consultar prazo vigente", description = "Retorna o dia, horário e fuso que definem o prazo atual.")
    @ApiResponse(responseCode = "200", description = "Regra de prazo vigente")
    RegraPrazoPedidoResponse consultarVigente();

    @Operation(summary = "Alterar prazo semanal", description = "Cria uma nova regra vigente e mantém as regras anteriores no histórico.")
    @ApiResponse(responseCode = "200", description = "Prazo atualizado")
    @ApiResponse(responseCode = "400", description = "Dia, horário ou fuso inválido", content = @Content)
    RegraPrazoPedidoResponse alterar(RegraPrazoPedidoRequest dados);

    @Operation(summary = "Consultar histórico de prazos", description = "Retorna as regras da mais recente para a mais antiga.")
    @ApiResponse(responseCode = "200", description = "Histórico de regras (pode ser vazio)")
    List<RegraPrazoPedidoResponse> historico();
}
