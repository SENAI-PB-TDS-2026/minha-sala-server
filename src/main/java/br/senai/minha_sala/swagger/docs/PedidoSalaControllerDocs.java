package br.senai.minha_sala.swagger.docs;

import br.senai.minha_sala.dto.AprovarPedidoSalaRequest;
import br.senai.minha_sala.dto.PedidoSalaPendenteResponse;
import br.senai.minha_sala.dto.PedidoSalaRequest;
import br.senai.minha_sala.dto.PedidoSalaResponse;
import br.senai.minha_sala.model.StatusPedido;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;

/**
 * Documentação Swagger das rotas de {@code /pedidos-sala}.
 * O {@code PedidoSalaController} implementa esta interface; as rotas e a lógica continuam no controller.
 * As rotas de lote ({@code /pedidos-sala/lotes}) são documentadas na SCRUM-361.
 */
@Tag(name = "Pedidos de sala", description = "Pedidos de sala avulsos e em lote, aprovação e recusa")
public interface PedidoSalaControllerDocs {

    @Operation(summary = "Listar pedidos de sala",
            description = "Retorna os pedidos avulsos e os de lote. Com o parâmetro status, retorna só os desse status.")
    @ApiResponse(responseCode = "200", description = "Lista de pedidos (pode ser vazia)")
    @ApiResponse(responseCode = "400", description = "Status inexistente no filtro", content = @Content)
    List<PedidoSalaResponse> listar(
            @Parameter(description = "Filtra pelo status. Sem ele, lista todos.", example = "PENDENTE")
            StatusPedido status);

    @Operation(summary = "Listar pedidos pendentes",
            description = "Retorna só os pedidos PENDENTE, com os dados completos da aula em vez de só o aulaId.")
    @ApiResponse(responseCode = "200", description = "Pedidos pendentes (pode ser vazia)")
    List<PedidoSalaPendenteResponse> listarPendentes();

    @Operation(summary = "Buscar pedido por ID")
    @ApiResponse(responseCode = "200", description = "Pedido encontrado")
    @ApiResponse(responseCode = "404", description = "Pedido não encontrado", content = @Content)
    PedidoSalaResponse buscarPorId(@Parameter(description = "ID do pedido", example = "1") Long id);

    @Operation(summary = "Criar pedido de sala",
            description = """
                    Cria um pedido PENDENTE para uma aula. Sem data, inicio e fim, o pedido usa os da aula.
                    O servidor preenche registradoEm, regraPrazoId, prazoLimite e tardio.
                    Um pedido recebido depois do prazo também é aceito (201), mas volta com tardio: true.""")
    @ApiResponse(responseCode = "201", description = "Pedido criado; a URL dele vai no cabeçalho Location")
    @ApiResponse(responseCode = "400",
            description = "Campo obrigatório ausente, só um dos horários informado, fim antes do início ou recebidoEm no futuro",
            content = @Content)
    @ApiResponse(responseCode = "404", description = "Aula não encontrada", content = @Content)
    ResponseEntity<PedidoSalaResponse> criar(PedidoSalaRequest dados);

    @Operation(summary = "Aprovar pedido",
            description = "Aprova o pedido e ocupa a sala informada na data e no horário do pedido.")
    @ApiResponse(responseCode = "200", description = "Pedido aprovado e sala ocupada")
    @ApiResponse(responseCode = "400",
            description = "salaId ausente, sala inativa, sem capacidade para a turma ou sem o recurso exigido pela aula",
            content = @Content)
    @ApiResponse(responseCode = "404", description = "Pedido ou sala não encontrado", content = @Content)
    @ApiResponse(responseCode = "409",
            description = "Pedido rejeitado, outro pedido da mesma aula já aprovado, aula já registrada em outra sala "
                    + "ou sala ocupada ou bloqueada no horário",
            content = @Content)
    PedidoSalaResponse aprovar(@Parameter(description = "ID do pedido", example = "1") Long id,
                               AprovarPedidoSalaRequest dados);

    @Operation(summary = "Recusar pedido", description = "Recusa um pedido PENDENTE. A sala não é ocupada.")
    @ApiResponse(responseCode = "200", description = "Pedido recusado (status REJEITADO)")
    @ApiResponse(responseCode = "404", description = "Pedido não encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "O pedido não está PENDENTE", content = @Content)
    PedidoSalaResponse recusar(@Parameter(description = "ID do pedido", example = "1") Long id);
}
