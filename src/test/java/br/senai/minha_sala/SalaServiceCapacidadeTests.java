package br.senai.minha_sala;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.senai.minha_sala.dto.OcupacaoRequest;
import br.senai.minha_sala.model.Aula;
import br.senai.minha_sala.model.Ocupacao;
import br.senai.minha_sala.model.Sala;
import br.senai.minha_sala.model.TipoSala;
import br.senai.minha_sala.model.Turma;
import br.senai.minha_sala.repository.AulaRepository;
import br.senai.minha_sala.repository.BloqueioRepository;
import br.senai.minha_sala.repository.OcupacaoRepository;
import br.senai.minha_sala.repository.SalaRepository;
import br.senai.minha_sala.service.SalaService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class SalaServiceCapacidadeTests {
    private static final Long SALA_ID = 10L;
    private static final Long AULA_ID = 20L;
    private static final LocalDate DATA = LocalDate.of(2026, 12, 10);
    private static final LocalTime INICIO = LocalTime.of(8, 0);
    private static final LocalTime FIM = LocalTime.of(9, 30);

    @Mock private SalaRepository salaRepository;
    @Mock private BloqueioRepository bloqueioRepository;
    @Mock private OcupacaoRepository ocupacaoRepository;
    @Mock private AulaRepository aulaRepository;

    private SalaService salaService;

    @BeforeEach
    void prepararServico() {
        salaService = new SalaService(salaRepository, bloqueioRepository, ocupacaoRepository, aulaRepository);
    }

    @Test
    void deveRejeitarTurmaMaiorQueCapacidadeAoRegistrarAulaSemSalvar() {
        prepararRegistroDeAula(20, 25);

        assertThatThrownBy(() -> salaService.registrarAulaEmSala(SALA_ID, AULA_ID))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        erro -> assertThat(erro.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(ocupacaoRepository, never()).save(any(Ocupacao.class));
    }

    @Test
    void deveAceitarCapacidadeIgualAoRegistrarAula() {
        prepararRegistroDeAula(20, 20);

        assertThatCode(() -> salaService.registrarAulaEmSala(SALA_ID, AULA_ID)).doesNotThrowAnyException();
        verify(ocupacaoRepository).save(any(Ocupacao.class));
    }

    @Test
    void deveAceitarCapacidadeSuperiorAoRegistrarAula() {
        prepararRegistroDeAula(25, 20);

        assertThatCode(() -> salaService.registrarAulaEmSala(SALA_ID, AULA_ID)).doesNotThrowAnyException();
        verify(ocupacaoRepository).save(any(Ocupacao.class));
    }

    @Test
    void deveRejeitarOcupacaoDiretaAcimaDaCapacidadeSemSalvar() {
        when(salaRepository.findByIdForUpdate(SALA_ID)).thenReturn(Optional.of(sala(20)));

        assertThatThrownBy(() -> salaService.criarOcupacao(SALA_ID, ocupacaoRequest(25)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        erro -> assertThat(erro.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(ocupacaoRepository, never()).save(any(Ocupacao.class));
    }

    @Test
    void deveAceitarOcupacaoDiretaComCapacidadeIgual() {
        prepararOcupacaoDireta(20);

        assertThatCode(() -> salaService.criarOcupacao(SALA_ID, ocupacaoRequest(20))).doesNotThrowAnyException();
        verify(ocupacaoRepository).save(any(Ocupacao.class));
    }

    @Test
    void deveAceitarOcupacaoDiretaComCapacidadeSuperior() {
        prepararOcupacaoDireta(25);

        assertThatCode(() -> salaService.criarOcupacao(SALA_ID, ocupacaoRequest(20))).doesNotThrowAnyException();
        verify(ocupacaoRepository).save(any(Ocupacao.class));
    }

    private void prepararRegistroDeAula(int capacidade, int quantidadeAlunos) {
        Turma turma = new Turma(30L, "Turma A", "Desenvolvimento", quantidadeAlunos);
        Aula aula = new Aula(AULA_ID, turma, "Ana Souza", DATA, INICIO, FIM, null);
        when(aulaRepository.findByIdForUpdate(AULA_ID)).thenReturn(Optional.of(aula));
        when(salaRepository.findByIdForUpdate(SALA_ID)).thenReturn(Optional.of(sala(capacidade)));
        if (quantidadeAlunos <= capacidade) {
            when(ocupacaoRepository.findByAulaId(AULA_ID)).thenReturn(Optional.empty());
            when(bloqueioRepository.buscarIdsSalasBloqueadas(DATA, INICIO, FIM, SALA_ID)).thenReturn(List.of());
            when(ocupacaoRepository.buscarIdsSalasOcupadas(DATA, INICIO, FIM, SALA_ID, null)).thenReturn(List.of());
            when(ocupacaoRepository.save(any(Ocupacao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
        }
    }

    private void prepararOcupacaoDireta(int capacidade) {
        when(salaRepository.findByIdForUpdate(SALA_ID)).thenReturn(Optional.of(sala(capacidade)));
        when(bloqueioRepository.buscarIdsSalasBloqueadas(DATA, INICIO, FIM, SALA_ID)).thenReturn(List.of());
        when(ocupacaoRepository.buscarIdsSalasOcupadas(DATA, INICIO, FIM, SALA_ID, null)).thenReturn(List.of());
        when(ocupacaoRepository.save(any(Ocupacao.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    private Sala sala(int capacidade) {
        return new Sala(SALA_ID, "Sala A", capacidade, TipoSala.SALA_DE_AULA, null, true);
    }

    private OcupacaoRequest ocupacaoRequest(int quantidadeAlunos) {
        return new OcupacaoRequest(DATA, INICIO, FIM, "Evento", quantidadeAlunos);
    }
}
