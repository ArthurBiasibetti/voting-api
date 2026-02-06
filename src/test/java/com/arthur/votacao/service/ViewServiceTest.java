package com.arthur.votacao.service;

import com.arthur.votacao.dto.view.*;
import com.arthur.votacao.entity.PautaEntity;
import com.arthur.votacao.entity.PautaResultEntity;
import com.arthur.votacao.entity.VotingSessionEntity;
import com.arthur.votacao.infrastructure.exception.NotFoundException;
import com.arthur.votacao.service.impl.ViewServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ViewServiceTest {

    @Mock
    private PautaService pautaService;

    @InjectMocks
    private ViewServiceImpl viewService;

    @Test
    void viewListPautas_shouldReturnSelectionWithPautasAndCreateOption() {
        PautaEntity p1 = new PautaEntity();
        p1.setId(1L);
        p1.setTitle("Pauta 1");

        PautaEntity p2 = new PautaEntity();
        p2.setId(2L);
        p2.setTitle("Pauta 2");

        Mockito.when(pautaService.findAll()).thenReturn(List.of(p1, p2));

        SelectionScreenViewDTO screen = viewService.viewListPautas();

        assertNotNull(screen);
        assertEquals("Pautas", screen.titulo());
        assertNotNull(screen.itens());
        assertEquals(3, screen.itens().size(), "Deve incluir 2 pautas + item de criar nova pauta");

        SelectionItemViewDTO i1 = screen.itens().getFirst();
        assertEquals("Pauta 1", i1.texto());
        assertEquals("/v1/view/pautas/resultado", i1.url());
        assertEquals(Map.of("pautaId", 1L), i1.body());

        SelectionItemViewDTO i2 = screen.itens().get(1);
        assertEquals("Pauta 2", i2.texto());
        assertEquals("/v1/view/pautas/resultado", i2.url());
        assertEquals(Map.of("pautaId", 2L), i2.body());

        SelectionItemViewDTO create = screen.itens().get(2);
        assertEquals("Criar nova pauta", create.texto());
        assertEquals("/v1/view/pautas/nova", create.url());
        assertEquals(Map.of(), create.body());

        Mockito.verify(pautaService).findAll();
    }

    @Test
    void viewCreatePauta_shouldReturnFormWithExpectedItemsAndButtons() {
        FormScreenViewDTO screen = viewService.viewCreatePauta();

        assertNotNull(screen);
        assertEquals("Nova pauta", screen.titulo());

        assertNotNull(screen.itens());
        assertEquals(3, screen.itens().size());

        assertInstanceOf(TextItemViewDTO.class, screen.itens().getFirst());
        TextItemViewDTO text0 = (TextItemViewDTO) screen.itens().get(0);
        assertEquals("Preencha os dados abaixo para cadastrar uma nova pauta.", text0.texto());

        assertInstanceOf(InputTextItemViewDTO.class, screen.itens().get(1));
        InputTextItemViewDTO title = (InputTextItemViewDTO) screen.itens().get(1);
        assertEquals("title", title.id());
        assertEquals("Título", title.titulo());
        assertEquals("", title.valor());

        assertInstanceOf(InputTextItemViewDTO.class, screen.itens().get(2));
        InputTextItemViewDTO desc = (InputTextItemViewDTO) screen.itens().get(2);
        assertEquals("description", desc.id());
        assertEquals("Descrição", desc.titulo());
        assertEquals("", desc.valor());

        assertNotNull(screen.botaoOk());
        assertEquals("Criar pauta", screen.botaoOk().texto());
        assertEquals("/v1/pautas", screen.botaoOk().url());
        assertEquals(Map.of(), screen.botaoOk().body());

        assertNotNull(screen.botaoCancelar());
        assertEquals("Cancelar", screen.botaoCancelar().texto());
        assertEquals("/v1/view/pautas", screen.botaoCancelar().url());
        assertEquals(Map.of(), screen.botaoCancelar().body());
    }

    @Test
    void viewResultPauta_shouldReturnFormWithVotingInfo_whenSessionExistsAndIsActive() {
        Long pautaId = 1L;

        Mockito.mock(VotingSessionEntity.class);
        Mockito.mock(PautaResultEntity.class);

        var typedSession = Mockito.mock(com.arthur.votacao.entity.VotingSessionEntity.class);
        Mockito.when(typedSession.getTimeRemainingSeconds()).thenReturn("30");

        var typedResult = Mockito.mock(com.arthur.votacao.entity.PautaResultEntity.class);
        Mockito.when(typedResult.getTotalYes()).thenReturn(10L);
        Mockito.when(typedResult.getTotalNo()).thenReturn(3L);
        Mockito.when(typedResult.getUpdatedAt()).thenReturn(OffsetDateTime.parse("2026-02-06T10:00:00Z"));

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);
        pauta.setTitle("Minha pauta");
        pauta.setSession(typedSession);
        pauta.setResult(typedResult);

        Mockito.when(pautaService.findById(pautaId)).thenReturn(pauta);

        FormScreenViewDTO screen = viewService.viewResultPauta(pautaId);

        assertNotNull(screen);
        assertEquals("### Minha pauta ###", screen.titulo());
        assertNotNull(screen.itens());
        assertFalse(screen.itens().isEmpty());

        assertNotNull(screen.botaoOk());
        assertEquals("Votar", screen.botaoOk().texto());
        assertEquals("/v1/view/pautas/votar", screen.botaoOk().url());
        assertEquals(Map.of("pautaId", pautaId), screen.botaoOk().body());

        assertNotNull(screen.botaoCancelar());
        assertEquals("Voltar", screen.botaoCancelar().texto());
        assertEquals("/v1/view/pautas", screen.botaoCancelar().url());

        String joinedText = screen.itens().stream()
                .filter(i -> i instanceof TextItemViewDTO)
                .map(i -> ((TextItemViewDTO) i).texto())
                .reduce("", (a, b) -> a + "\n" + b);

        assertTrue(joinedText.contains("Resultado parcial da votação"));
        assertTrue(joinedText.contains("Votação ativa: Sim"));
        assertTrue(joinedText.contains("Tempo restante (segundos): 30"));
        assertTrue(joinedText.contains("SIM: 10"));
        assertTrue(joinedText.contains("NÃO: 3"));

        Mockito.verify(pautaService).findById(pautaId);
    }

    @Test
    void viewResultPauta_shouldReturnFormWithOpenSessionInput_whenSessionIsNull() {
        Long pautaId = 2L;

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);
        pauta.setTitle("Pauta sem sessão");
        pauta.setSession(null);
        pauta.setResult(null);

        Mockito.when(pautaService.findById(pautaId)).thenReturn(pauta);
        FormScreenViewDTO screen = viewService.viewResultPauta(pautaId);

        assertNotNull(screen);
        assertEquals("### Pauta sem sessão ###", screen.titulo());

        assertNotNull(screen.itens());
        assertEquals(2, screen.itens().size(), "Deve ter TEXTO + INPUT_NUMERICO");

        assertInstanceOf(TextItemViewDTO.class, screen.itens().get(0));
        assertTrue(((TextItemViewDTO) screen.itens().get(0)).texto()
                .contains("ainda não foi iniciada"));

        assertInstanceOf(InputNumericItemViewDTO.class, screen.itens().get(1));
        InputNumericItemViewDTO input = (InputNumericItemViewDTO) screen.itens().get(1);
        assertEquals("durationMinutes", input.id());
        assertEquals("Duração da sessão (minutos)", input.titulo());
        assertEquals(1, input.valor());

        assertNotNull(screen.botaoOk());
        assertEquals("Abrir sessão de votação", screen.botaoOk().texto());
        assertEquals("/v1/pautas/" + pautaId + "/sessions", screen.botaoOk().url());
        assertEquals(Map.of(), screen.botaoOk().body());

        assertNotNull(screen.botaoCancelar());
        assertEquals("/v1/view/pautas", screen.botaoCancelar().url());
    }

    @Test
    void viewVotePauta_shouldReturnVoteForm_whenPautaExists() {
        Long pautaId = 1L;

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);
        pauta.setTitle("Pauta A");

        Mockito.when(pautaService.findById(pautaId)).thenReturn(pauta);

        FormScreenViewDTO screen = viewService.viewVotePauta(pautaId);

        assertNotNull(screen);
        assertEquals("Votar na Pauta - Pauta A", screen.titulo());

        assertNotNull(screen.itens());
        assertEquals(3, screen.itens().size());

        assertInstanceOf(TextItemViewDTO.class, screen.itens().get(0));
        assertTrue(((TextItemViewDTO) screen.itens().get(0)).texto().contains("Informe seu CPF"));

        assertInstanceOf(InputTextItemViewDTO.class, screen.itens().get(1));
        InputTextItemViewDTO cpf = (InputTextItemViewDTO) screen.itens().get(1);
        assertEquals("cpf", cpf.id());
        assertEquals("CPF", cpf.titulo());

        assertInstanceOf(InputTextItemViewDTO.class, screen.itens().get(2));
        InputTextItemViewDTO vote = (InputTextItemViewDTO) screen.itens().get(2);
        assertEquals("vote", vote.id());
        assertEquals("Voto (SIM/NAO)", vote.titulo());
        assertEquals("SIM", vote.valor());

        assertNotNull(screen.botaoOk());
        assertEquals("Confirmar voto", screen.botaoOk().texto());
        assertEquals("/v1/pautas/" + pautaId + "/votos", screen.botaoOk().url());

        assertNotNull(screen.botaoCancelar());
        assertEquals("Voltar", screen.botaoCancelar().texto());
        assertEquals("/v1/view/pautas/resultado", screen.botaoCancelar().url());
        assertEquals(Map.of("pautaId", pautaId), screen.botaoCancelar().body());

        Mockito.verify(pautaService).findById(pautaId);
    }

    @Test
    void viewVotePauta_shouldThrowNotFound_whenPautaIsNull() {
        Long pautaId = 99L;

        Mockito.when(pautaService.findById(pautaId)).thenReturn(null);

        NotFoundException ex = assertThrows(NotFoundException.class, () -> viewService.viewVotePauta(pautaId));

        assertEquals("Pauta not found with Id: " + pautaId, ex.getMessage());
        assertEquals("RESOURCE_NOT_FOUND", ex.getErrorCode());
        assertEquals(404, ex.getStatus().value());
    }
}