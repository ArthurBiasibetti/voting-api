package com.arthur.votacao.service;

import com.arthur.votacao.entity.PautaEntity;
import com.arthur.votacao.entity.VotingSessionEntity;
import com.arthur.votacao.infrastructure.exception.BusinessException;
import com.arthur.votacao.infrastructure.exception.NotFoundException;
import com.arthur.votacao.repository.VotingSessionRepository;
import com.arthur.votacao.service.impl.VotingSessionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class VotingSessionServiceTest {

    @Mock
    private VotingSessionRepository votingSessionRepository;

    @Mock
    private PautaService pautaService;

    private VotingSessionServiceImpl createServiceWithClock(Clock clock) {
        return new VotingSessionServiceImpl(votingSessionRepository, pautaService, clock);
    }

    @Test
    void openSession_shouldThrowBusinessException_whenSessionAlreadyExists() {
        Long pautaId = 1L;

        Mockito.when(votingSessionRepository.existsByPautaId(pautaId)).thenReturn(true);

        VotingSessionServiceImpl service = createServiceWithClock(Clock.systemUTC());

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> service.openSession(pautaId, Duration.ofMinutes(5))
        );

        assertEquals("Voting session already exists for this pauta", ex.getMessage());

        Mockito.verify(pautaService, Mockito.never()).findById(Mockito.anyLong());
        Mockito.verify(votingSessionRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    void openSession_shouldUseDefaultDuration_whenDurationIsNull() {
        Long pautaId = 1L;

        Mockito.when(votingSessionRepository.existsByPautaId(pautaId)).thenReturn(false);

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        Mockito.when(pautaService.findById(pautaId)).thenReturn(pauta);

        Instant fixedInstant = Instant.parse("2026-02-06T12:00:00Z");
        Clock fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC);

        VotingSessionServiceImpl service = createServiceWithClock(fixedClock);

        ArgumentCaptor<VotingSessionEntity> captor = ArgumentCaptor.forClass(VotingSessionEntity.class);

        Mockito.when(votingSessionRepository.save(Mockito.any(VotingSessionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VotingSessionEntity saved = service.openSession(pautaId, null);

        Mockito.verify(votingSessionRepository).save(captor.capture());
        VotingSessionEntity toSave = captor.getValue();

        OffsetDateTime expectedStart = OffsetDateTime.ofInstant(fixedInstant, ZoneOffset.UTC);
        OffsetDateTime expectedEnd = expectedStart.plusMinutes(1);

        assertNotNull(saved);
        assertNotNull(toSave);
        assertEquals(pautaId, toSave.getPauta().getId());
        assertEquals(expectedStart, toSave.getStartTime());
        assertEquals(expectedEnd, toSave.getEndTime());
    }

    @Test
    void openSession_shouldUseDefaultDuration_whenDurationIsZeroOrNegative() {
        Long pautaId = 1L;

        Mockito.when(votingSessionRepository.existsByPautaId(pautaId)).thenReturn(false);

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        Mockito.when(pautaService.findById(pautaId)).thenReturn(pauta);

        Instant fixedInstant = Instant.parse("2026-02-06T12:00:00Z");
        Clock fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC);

        VotingSessionServiceImpl service = createServiceWithClock(fixedClock);

        Mockito.when(votingSessionRepository.save(Mockito.any(VotingSessionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VotingSessionEntity savedZero = service.openSession(pautaId, Duration.ZERO);

        OffsetDateTime expectedStart = OffsetDateTime.ofInstant(fixedInstant, ZoneOffset.UTC);
        OffsetDateTime expectedEnd = expectedStart.plusMinutes(1);

        assertEquals(expectedStart, savedZero.getStartTime());
        assertEquals(expectedEnd, savedZero.getEndTime());

        VotingSessionEntity savedNegative = service.openSession(pautaId, Duration.ofSeconds(-10));

        assertEquals(expectedStart, savedNegative.getStartTime());
        assertEquals(expectedEnd, savedNegative.getEndTime());
    }

    @Test
    void openSession_shouldUseProvidedDuration_whenDurationIsValid() {
        Long pautaId = 1L;

        Mockito.when(votingSessionRepository.existsByPautaId(pautaId)).thenReturn(false);

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        Mockito.when(pautaService.findById(pautaId)).thenReturn(pauta);

        Instant fixedInstant = Instant.parse("2026-02-06T12:00:00Z");
        Clock fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC);

        VotingSessionServiceImpl service = createServiceWithClock(fixedClock);

        Mockito.when(votingSessionRepository.save(Mockito.any(VotingSessionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Duration duration = Duration.ofMinutes(10);

        VotingSessionEntity saved = service.openSession(pautaId, duration);

        OffsetDateTime expectedStart = OffsetDateTime.ofInstant(fixedInstant, ZoneOffset.UTC);
        OffsetDateTime expectedEnd = expectedStart.plusMinutes(10);

        assertEquals(expectedStart, saved.getStartTime());
        assertEquals(expectedEnd, saved.getEndTime());
    }

    @Test
    void findByPautaId_shouldReturnSession_whenExists() {
        Long pautaId = 1L;

        VotingSessionEntity session = new VotingSessionEntity();
        session.setId(10L);

        Mockito.when(votingSessionRepository.findByPautaId(pautaId))
                .thenReturn(Optional.of(session));

        VotingSessionServiceImpl service = createServiceWithClock(Clock.systemUTC());

        VotingSessionEntity result = service.findByPautaId(pautaId);

        assertNotNull(result);
        assertEquals(10L, result.getId());
    }

    @Test
    void findByPautaId_shouldThrowNotFound_whenMissing() {
        Long pautaId = 99L;

        Mockito.when(votingSessionRepository.findByPautaId(pautaId))
                .thenReturn(Optional.empty());

        VotingSessionServiceImpl service = createServiceWithClock(Clock.systemUTC());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> service.findByPautaId(pautaId)
        );

        assertEquals("Voting session not found for pauta id: " + pautaId, ex.getMessage());
        assertEquals("RESOURCE_NOT_FOUND", ex.getErrorCode());
        assertEquals(404, ex.getStatus().value());
    }

    @Test
    void isSessionOpen_shouldReturnTrue_whenNowIsWithinInterval_inclusive() {
        Instant fixedInstant = Instant.parse("2026-02-06T12:00:00Z");
        Clock fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC);

        VotingSessionServiceImpl service = createServiceWithClock(fixedClock);

        OffsetDateTime now = OffsetDateTime.ofInstant(fixedInstant, ZoneOffset.UTC);

        VotingSessionEntity session = VotingSessionEntity.builder()
                .startTime(now)
                .endTime(now.plusMinutes(1))
                .build();

        assertTrue(service.isSessionOpen(session), "Deve estar aberto no startTime");

        VotingSessionEntity sessionEndInclusive = VotingSessionEntity.builder()
                .startTime(now.minusMinutes(1))
                .endTime(now)
                .build();

        assertTrue(service.isSessionOpen(sessionEndInclusive), "Deve estar aberto no endTime");
    }

    @Test
    void isSessionOpen_shouldReturnFalse_whenNowIsBeforeStart_orAfterEnd() {
        Instant fixedInstant = Instant.parse("2026-02-06T12:00:00Z");
        Clock fixedClock = Clock.fixed(fixedInstant, ZoneOffset.UTC);

        VotingSessionServiceImpl service = createServiceWithClock(fixedClock);

        OffsetDateTime now = OffsetDateTime.ofInstant(fixedInstant, ZoneOffset.UTC);

        VotingSessionEntity beforeStart = VotingSessionEntity.builder()
                .startTime(now.plusSeconds(1))
                .endTime(now.plusMinutes(1))
                .build();
        assertFalse(service.isSessionOpen(beforeStart), "Não pode estar aberto antes do startTime");

        VotingSessionEntity afterEnd = VotingSessionEntity.builder()
                .startTime(now.minusMinutes(2))
                .endTime(now.minusSeconds(1))
                .build();
        assertFalse(service.isSessionOpen(afterEnd), "Não pode estar aberto depois do endTime");
    }
}
