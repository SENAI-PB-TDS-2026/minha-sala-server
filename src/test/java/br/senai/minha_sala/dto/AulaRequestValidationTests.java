package br.senai.minha_sala.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * SCRUM-313: validação de datas e horários de aula no {@link AulaRequest}.
 * Usa apenas o Bean Validation (Hibernate Validator), sem banco de dados e sem subir o servidor.
 */
class AulaRequestValidationTests {
    private static final Long TURMA_ID = 1L;
    private static final String DOCENTE = "Maria Souza";
    private static final LocalDate DATA = LocalDate.of(2026, 12, 14);
    private static final LocalTime INICIO = LocalTime.of(8, 0);

    private static ValidatorFactory fabrica;
    private static Validator validador;

    @BeforeAll
    static void criarValidador() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterAll
    static void fecharValidador() {
        fabrica.close();
    }

    private static AulaRequest aula(Long turmaId, String docente, LocalDate data, LocalTime inicio, LocalTime fim) {
        return new AulaRequest(turmaId, docente, data, inicio, fim, null);
    }

    private static Set<ConstraintViolation<AulaRequest>> validar(AulaRequest request) {
        return validador.validate(request);
    }

    private static boolean temViolacao(Set<ConstraintViolation<AulaRequest>> violacoes, String campo, String mensagem) {
        return violacoes.stream().anyMatch(v ->
                v.getPropertyPath().toString().equals(campo) && v.getMessage().equals(mensagem));
    }

    @Test
    @DisplayName("Aceita aula com horário de fim posterior ao de início")
    void aceitaFimPosteriorAoInicio() {
        AulaRequest request = aula(TURMA_ID, DOCENTE, DATA, INICIO, LocalTime.of(10, 0));

        assertThat(validar(request)).isEmpty();
        assertThat(request.isFimPosteriorAoInicio()).isTrue();
    }

    @Test
    @DisplayName("Aceita fim apenas um minuto depois do início (limite)")
    void aceitaFimUmMinutoDepoisDoInicio() {
        assertThat(validar(aula(TURMA_ID, DOCENTE, DATA, INICIO, INICIO.plusMinutes(1)))).isEmpty();
    }

    @Test
    @DisplayName("Rejeita aula com horário de fim igual ao de início")
    void rejeitaFimIgualAoInicio() {
        Set<ConstraintViolation<AulaRequest>> violacoes = validar(aula(TURMA_ID, DOCENTE, DATA, INICIO, INICIO));

        assertThat(violacoes).hasSize(1);
        assertThat(temViolacao(violacoes, "fimPosteriorAoInicio",
                "O horário de fim deve ser posterior ao horário de início")).isTrue();
    }

    @Test
    @DisplayName("Rejeita aula com horário de fim anterior ao de início")
    void rejeitaFimAnteriorAoInicio() {
        Set<ConstraintViolation<AulaRequest>> violacoes =
                validar(aula(TURMA_ID, DOCENTE, DATA, INICIO, LocalTime.of(7, 0)));

        assertThat(violacoes).hasSize(1);
        assertThat(temViolacao(violacoes, "fimPosteriorAoInicio",
                "O horário de fim deve ser posterior ao horário de início")).isTrue();
    }

    @Test
    @DisplayName("Rejeita aula sem docente (nulo ou em branco)")
    void rejeitaSemDocente() {
        assertThat(temViolacao(validar(aula(TURMA_ID, null, DATA, INICIO, LocalTime.of(10, 0))),
                "docente", "O docente deve ser informado")).isTrue();
        assertThat(temViolacao(validar(aula(TURMA_ID, "   ", DATA, INICIO, LocalTime.of(10, 0))),
                "docente", "O docente deve ser informado")).isTrue();
    }

    @Test
    @DisplayName("Rejeita aula sem turma")
    void rejeitaSemTurma() {
        Set<ConstraintViolation<AulaRequest>> violacoes = validar(aula(null, DOCENTE, DATA, INICIO, LocalTime.of(10, 0)));

        assertThat(violacoes).hasSize(1);
        assertThat(temViolacao(violacoes, "turmaId", "A turma deve ser informada")).isTrue();
    }

    @Test
    @DisplayName("Rejeita aula sem data")
    void rejeitaSemData() {
        Set<ConstraintViolation<AulaRequest>> violacoes = validar(aula(TURMA_ID, DOCENTE, null, INICIO, LocalTime.of(10, 0)));

        assertThat(violacoes).hasSize(1);
        assertThat(temViolacao(violacoes, "data", "A data deve ser informada")).isTrue();
    }

    @Test
    @DisplayName("Rejeita aula sem horário de início")
    void rejeitaSemInicio() {
        Set<ConstraintViolation<AulaRequest>> violacoes = validar(aula(TURMA_ID, DOCENTE, DATA, null, LocalTime.of(10, 0)));

        assertThat(violacoes).hasSize(1);
        assertThat(temViolacao(violacoes, "inicio", "O horário de início deve ser informado")).isTrue();
    }

    @Test
    @DisplayName("Rejeita aula sem horário de fim")
    void rejeitaSemFim() {
        Set<ConstraintViolation<AulaRequest>> violacoes = validar(aula(TURMA_ID, DOCENTE, DATA, INICIO, null));

        assertThat(violacoes).hasSize(1);
        assertThat(temViolacao(violacoes, "fim", "O horário de fim deve ser informado")).isTrue();
    }

    @Test
    @DisplayName("Rejeita aula sem nenhum campo obrigatório, apontando todos eles")
    void rejeitaSemTodosOsCamposObrigatorios() {
        Set<ConstraintViolation<AulaRequest>> violacoes = validar(aula(null, null, null, null, null));

        assertThat(violacoes)
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("turmaId", "docente", "data", "inicio", "fim");
    }
}
