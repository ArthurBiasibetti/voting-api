package com.arthur.votacao.controller.V1;

import com.arthur.votacao.dto.request.CreatePautaRequestDTO;
import com.arthur.votacao.dto.view.SelectionScreenViewDTO;
import com.arthur.votacao.infrastructure.exception.ErrorResponse;
import com.arthur.votacao.service.PautaService;

import com.arthur.votacao.service.ViewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pautas")
@RequiredArgsConstructor
@Tag(name = "Pautas", description = "Endpoints para gerenciamento de pautas")
public class PautaController {
    private final PautaService pautaService;
    private final ViewService viewService;

    @Operation(summary = "Create a new pauta")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pauta created successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request / domain validation - BUSINESS_ERROR",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<SelectionScreenViewDTO> create(@RequestBody CreatePautaRequestDTO dto) {
        pautaService.create(dto);
        SelectionScreenViewDTO view = viewService.viewListPautas();

        return ResponseEntity.status(HttpStatus.CREATED).body(view);
    }
}
