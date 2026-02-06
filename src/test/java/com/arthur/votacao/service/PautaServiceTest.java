package com.arthur.votacao.service;

import com.arthur.votacao.dto.request.CreatePautaRequestDTO;
import com.arthur.votacao.entity.PautaEntity;
import com.arthur.votacao.infrastructure.exception.NotFoundException;
import com.arthur.votacao.repository.PautaRepository;
import com.arthur.votacao.service.impl.PautaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class PautaServiceTest {
    @Mock
    private PautaRepository pautaRepository;

    @InjectMocks
    private PautaServiceImpl pautaService;

    @Test
    void shouldCreatePautaSuccessfully() {
        String pautaTitle = "Budget approval";
        String pautaDescription = "Approve the annual budget";

        ArgumentCaptor<PautaEntity> pautaCaptor =
                ArgumentCaptor.forClass(PautaEntity.class);

        Mockito.when(pautaRepository.save(Mockito.any(PautaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreatePautaRequestDTO createPautaRequestDto = new CreatePautaRequestDTO(pautaTitle, pautaDescription);
        pautaService.create(createPautaRequestDto);

        Mockito.verify(pautaRepository).save(pautaCaptor.capture());

        PautaEntity result = pautaCaptor.getValue();

        assertNotNull(result, "Result should not be null");
        assertNotNull(result.getCreatedAt(), "createdAt should not be null");
        assertEquals(pautaTitle, result.getTitle(), "Title should match");
        assertEquals(pautaDescription, result.getDescription(), "Description should match");
    }

    @Test
    void shouldThrowExceptionWhenPautaNotFound() {
        Long pautaId = 99L;

        Mockito.when(pautaRepository.findById(pautaId))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> pautaService.findById(pautaId)
        );

        assertEquals("Pauta not found with id: "+ 99L, exception.getMessage(), "Error message should match");
        assertEquals("RESOURCE_NOT_FOUND", exception.getErrorCode(), "Error code should match");
        assertEquals(404, exception.getStatus().value(), "HTTP status should be 404");
    }
}
