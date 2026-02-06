package com.arthur.votacao.service;

import com.arthur.votacao.dto.event.VoteCreatedEventDTO;
import com.arthur.votacao.entity.PautaEntity;
import com.arthur.votacao.entity.PautaResultEntity;
import com.arthur.votacao.enums.VoteValueEnum;
import com.arthur.votacao.infrastructure.exception.NotFoundException;
import com.arthur.votacao.repository.PautaRepository;
import com.arthur.votacao.repository.PautaResultRepository;
import com.arthur.votacao.service.impl.PautaResultServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class PautaResultServiceTest {

    @Mock
    private PautaResultRepository pautaResultRepository;

    @Mock
    private PautaRepository pautaRepository;

    @InjectMocks
    private PautaResultServiceImpl pautaResultService;

    @Test
    void shouldIncrementYesWhenResultExistsAndVoteIsSIM() {
        Long pautaId = 1L;

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        OffsetDateTime oldUpdatedAt = OffsetDateTime.now().minusMinutes(5);

        PautaResultEntity existing = PautaResultEntity.builder()
                .pauta(pauta)
                .totalYes(3L)
                .totalNo(2L)
                .updatedAt(oldUpdatedAt)
                .build();

        Mockito.when(pautaResultRepository.findById(pautaId))
                .thenReturn(Optional.of(existing));

        ArgumentCaptor<PautaResultEntity> captor =
                ArgumentCaptor.forClass(PautaResultEntity.class);

        VoteCreatedEventDTO event = new VoteCreatedEventDTO(1L, pautaId, "85807788087", VoteValueEnum.SIM);

        pautaResultService.processVote(event);

        Mockito.verify(pautaResultRepository).save(captor.capture());
        PautaResultEntity saved = captor.getValue();

        assertNotNull(saved, "Saved result should not be null");
        assertEquals(4L, saved.getTotalYes(), "totalYes should increment by 1");
        assertEquals(2L, saved.getTotalNo(), "totalNo should remain unchanged");
        assertNotNull(saved.getUpdatedAt(), "updatedAt should not be null");
        assertTrue(saved.getUpdatedAt().isAfter(oldUpdatedAt) || saved.getUpdatedAt().isEqual(oldUpdatedAt),
                "updatedAt should be updated");

        Mockito.verify(pautaRepository, Mockito.never()).findById(Mockito.anyLong());
    }

    @Test
    void shouldIncrementNoWhenResultExistsAndVoteIsNAO() {
        Long pautaId = 1L;

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        PautaResultEntity existing = PautaResultEntity.builder()
                .pauta(pauta)
                .totalYes(0L)
                .totalNo(0L)
                .updatedAt(OffsetDateTime.now().minusMinutes(1))
                .build();

        Mockito.when(pautaResultRepository.findById(pautaId))
                .thenReturn(Optional.of(existing));

        ArgumentCaptor<PautaResultEntity> captor =
                ArgumentCaptor.forClass(PautaResultEntity.class);

        VoteCreatedEventDTO event = new VoteCreatedEventDTO(1L, pautaId, "85807788087", VoteValueEnum.NAO);

        pautaResultService.processVote(event);

        Mockito.verify(pautaResultRepository).save(captor.capture());
        PautaResultEntity saved = captor.getValue();

        assertNotNull(saved, "Saved result should not be null");
        assertEquals(0L, saved.getTotalYes(), "totalYes should remain unchanged");
        assertEquals(1L, saved.getTotalNo(), "totalNo should increment by 1");
        assertNotNull(saved.getUpdatedAt(), "updatedAt should not be null");

        Mockito.verify(pautaRepository, Mockito.never()).findById(Mockito.anyLong());
    }

    @Test
    void shouldCreateNewResultWhenMissingAndVoteIsSIM() {
        Long pautaId = 1L;

        Mockito.when(pautaResultRepository.findById(pautaId))
                .thenReturn(Optional.empty());

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        Mockito.when(pautaRepository.findById(pautaId))
                .thenReturn(Optional.of(pauta));

        ArgumentCaptor<PautaResultEntity> captor =
                ArgumentCaptor.forClass(PautaResultEntity.class);

        VoteCreatedEventDTO event = new VoteCreatedEventDTO(1L, pautaId, "85807788087", VoteValueEnum.SIM);

        pautaResultService.processVote(event);

        Mockito.verify(pautaResultRepository).save(captor.capture());
        PautaResultEntity saved = captor.getValue();

        assertNotNull(saved, "Saved result should not be null");
        assertNotNull(saved.getPauta(), "Pauta should not be null");
        assertEquals(pautaId, saved.getPauta().getId(), "Pauta id should match");
        assertEquals(1L, saved.getTotalYes(), "totalYes should start at 0 and increment to 1");
        assertEquals(0L, saved.getTotalNo(), "totalNo should start at 0");
        assertNotNull(saved.getUpdatedAt(), "updatedAt should not be null");

        Mockito.verify(pautaRepository).findById(pautaId);
    }

    @Test
    void shouldCreateNewResultWhenMissingAndVoteIsNAO() {
        Long pautaId = 1L;

        Mockito.when(pautaResultRepository.findById(pautaId))
                .thenReturn(Optional.empty());

        PautaEntity pauta = new PautaEntity();
        pauta.setId(pautaId);

        Mockito.when(pautaRepository.findById(pautaId))
                .thenReturn(Optional.of(pauta));

        ArgumentCaptor<PautaResultEntity> captor =
                ArgumentCaptor.forClass(PautaResultEntity.class);

        VoteCreatedEventDTO event = new VoteCreatedEventDTO(1L, pautaId, "85807788087", VoteValueEnum.NAO);

        pautaResultService.processVote(event);

        Mockito.verify(pautaResultRepository).save(captor.capture());
        PautaResultEntity saved = captor.getValue();

        assertNotNull(saved, "Saved result should not be null");
        assertNotNull(saved.getPauta(), "Pauta should not be null");
        assertEquals(pautaId, saved.getPauta().getId(), "Pauta id should match");
        assertEquals(0L, saved.getTotalYes(), "totalYes should start at 0");
        assertEquals(1L, saved.getTotalNo(), "totalNo should start at 0 and increment to 1");
        assertNotNull(saved.getUpdatedAt(), "updatedAt should not be null");

        Mockito.verify(pautaRepository).findById(pautaId);
    }

    @Test
    void shouldThrowExceptionWhenPautaNotFoundWhileCreatingNewResult() {
        Long pautaId = 99L;

        Mockito.when(pautaResultRepository.findById(pautaId))
                .thenReturn(Optional.empty());

        Mockito.when(pautaRepository.findById(pautaId))
                .thenReturn(Optional.empty());

        VoteCreatedEventDTO event = new VoteCreatedEventDTO(1L, pautaId, "85807788087", VoteValueEnum.SIM);

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> pautaResultService.processVote(event)
        );

        assertEquals("Pauta not found: " + pautaId, exception.getMessage(), "Error message should match");
        assertEquals("RESOURCE_NOT_FOUND", exception.getErrorCode(), "Error code should match");
        assertEquals(404, exception.getStatus().value(), "HTTP status should be 404");

        Mockito.verify(pautaResultRepository, Mockito.never()).save(Mockito.any());
    }
}