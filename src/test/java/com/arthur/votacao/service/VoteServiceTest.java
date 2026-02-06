package com.arthur.votacao.service;

import com.arthur.votacao.dto.event.VoteCreatedEventDTO;
import com.arthur.votacao.dto.request.VoteRequestDTO;
import com.arthur.votacao.entity.PautaEntity;
import com.arthur.votacao.entity.VoteEntity;
import com.arthur.votacao.entity.VotingSessionEntity;
import com.arthur.votacao.enums.VoteValueEnum;
import com.arthur.votacao.infrastructure.exception.BusinessException;
import com.arthur.votacao.producer.VoteEventPublisher;
import com.arthur.votacao.repository.VoteRepository;
import com.arthur.votacao.service.impl.VoteServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private VotingSessionService votingSessionService;

    @Mock
    private VoteEventPublisher eventPublisher;

    @InjectMocks
    private VoteServiceImpl voteService;

    @Test
    void shouldVoteSuccessfullyAndPublishEvent() {
        Long pautaId = 1L;
        String cpf = "85807788087";
        VoteValueEnum voteValue = VoteValueEnum.SIM;

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        VotingSessionEntity session = new VotingSessionEntity();
        session.setId(10L);
        session.setPauta(pauta);

        VoteRequestDTO request = new VoteRequestDTO(cpf, voteValue);

        Mockito.when(votingSessionService.findByPautaId(pautaId)).thenReturn(session);
        Mockito.when(votingSessionService.isSessionOpen(session)).thenReturn(true);

        Mockito.when(voteRepository.existsByPautaIdAndAssociateCpf(pautaId, cpf)).thenReturn(false);

        ArgumentCaptor<VoteEntity> voteCaptor = ArgumentCaptor.forClass(VoteEntity.class);

        Mockito.when(voteRepository.save(Mockito.any(VoteEntity.class)))
                .thenAnswer(invocation -> {
                    VoteEntity v = invocation.getArgument(0);
                    v.setId(999L);
                    return v;
                });
        ArgumentCaptor<VoteCreatedEventDTO> eventCaptor = ArgumentCaptor.forClass(VoteCreatedEventDTO.class);

        VoteEntity saved = voteService.vote(pautaId, request);

        Mockito.verify(voteRepository).save(voteCaptor.capture());
        VoteEntity voteToSave = voteCaptor.getValue();

        assertNotNull(voteToSave, "VoteEntity salvo não pode ser null");
        assertNotNull(voteToSave.getPauta(), "Pauta não pode ser null");
        assertEquals(pautaId, voteToSave.getPauta().getId(), "PautaId deve bater");
        assertEquals(cpf, voteToSave.getAssociateCpf(), "CPF deve bater");
        assertEquals(voteValue, voteToSave.getVote(), "Voto deve bater");
        assertNotNull(voteToSave.getVotedAt(), "votedAt deve ser preenchido");

        assertNotNull(saved, "Retorno não pode ser null");
        assertEquals(999L, saved.getId(), "Deve retornar a entidade salva (com id simulado)");

        Mockito.verify(eventPublisher).publish(eventCaptor.capture());
        VoteCreatedEventDTO published = eventCaptor.getValue();

        assertNotNull(published, "Evento publicado não pode ser null");
        assertEquals(10L, published.sessionId(), "sessionId deve bater");
        assertEquals(pautaId, published.pautaId(), "pautaId deve bater");
        assertEquals(cpf, published.associateCpf(), "cpf deve bater");
        assertEquals(voteValue, published.vote(), "vote deve bater");

        Mockito.verify(votingSessionService).findByPautaId(pautaId);
        Mockito.verify(votingSessionService).isSessionOpen(session);
        Mockito.verify(voteRepository).existsByPautaIdAndAssociateCpf(pautaId, cpf);
    }

    @Test
    void shouldThrowBusinessExceptionWhenSessionIsClosed() {
        Long pautaId = 1L;
        VoteRequestDTO request = new VoteRequestDTO("85807788087", VoteValueEnum.SIM);

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        VotingSessionEntity session = new VotingSessionEntity();
        session.setId(10L);
        session.setPauta(pauta);

        Mockito.when(votingSessionService.findByPautaId(pautaId)).thenReturn(session);
        Mockito.when(votingSessionService.isSessionOpen(session)).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class, () -> voteService.vote(pautaId, request));
        assertEquals("Voting session is closed", ex.getMessage());

        Mockito.verify(voteRepository, Mockito.never()).save(Mockito.any());
        Mockito.verify(eventPublisher, Mockito.never()).publish(Mockito.any());

        Mockito.verify(voteRepository, Mockito.never()).existsByPautaIdAndAssociateCpf(Mockito.anyLong(), Mockito.anyString());
    }

    @Test
    void shouldThrowBusinessExceptionWhenAssociateAlreadyVoted() {
        Long pautaId = 1L;
        String cpf = "85807788087";

        VoteRequestDTO request = new VoteRequestDTO(cpf, VoteValueEnum.NAO);

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        VotingSessionEntity session = new VotingSessionEntity();
        session.setId(10L);
        session.setPauta(pauta);

        Mockito.when(votingSessionService.findByPautaId(pautaId)).thenReturn(session);
        Mockito.when(votingSessionService.isSessionOpen(session)).thenReturn(true);

        Mockito.when(voteRepository.existsByPautaIdAndAssociateCpf(pautaId, cpf)).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> voteService.vote(pautaId, request));
        assertEquals("Associate has already voted in this session", ex.getMessage());

        Mockito.verify(voteRepository, Mockito.never()).save(Mockito.any());
        Mockito.verify(eventPublisher, Mockito.never()).publish(Mockito.any());
    }

    @Test
    void shouldSetVotedAtWhenSavingVote() {
        Long pautaId = 1L;
        String cpf = "85807788087";

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        VotingSessionEntity session = new VotingSessionEntity();
        session.setId(10L);
        session.setPauta(pauta);

        Mockito.when(votingSessionService.findByPautaId(pautaId)).thenReturn(session);
        Mockito.when(votingSessionService.isSessionOpen(session)).thenReturn(true);
        Mockito.when(voteRepository.existsByPautaIdAndAssociateCpf(pautaId, cpf)).thenReturn(false);

        ArgumentCaptor<VoteEntity> voteCaptor = ArgumentCaptor.forClass(VoteEntity.class);

        Mockito.when(voteRepository.save(Mockito.any(VoteEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VoteRequestDTO request = new VoteRequestDTO(cpf, VoteValueEnum.SIM);
        VoteEntity saved = voteService.vote(pautaId, request);

        Mockito.verify(voteRepository).save(voteCaptor.capture());
        VoteEntity toSave = voteCaptor.getValue();

        assertNotNull(toSave.getVotedAt());
        assertNotNull(saved.getVotedAt());

        assertTrue(toSave.getVotedAt().isBefore(OffsetDateTime.now().plusSeconds(1)));
    }
}
