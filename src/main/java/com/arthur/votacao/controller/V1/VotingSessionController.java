package com.arthur.votacao.controller.V1;

import com.arthur.votacao.dto.view.FormScreenViewDTO;
import com.arthur.votacao.infrastructure.exception.ErrorResponse;
import com.arthur.votacao.service.ViewService;
import com.arthur.votacao.service.VotingSessionService;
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

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/pautas")
@RequiredArgsConstructor
@Tag(name = "Voting Sessions", description = "Endpoints to open and manage voting sessions")
public class VotingSessionController {
    private final VotingSessionService votingSessionService;
    private final ViewService viewService;

    @Operation(summary = "Open a voting session for a given pauta")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Session opened successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid durationMinutes or invalid request - BUSINESS_ERROR",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pauta not found - RESOURCE_NOT_FOUND",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Session already exists for this pauta - BUSINESS_ERROR",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping("/{pautaId}/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<FormScreenViewDTO> openSession(
            @PathVariable Long pautaId,
            @RequestParam(required = false) Integer durationMinutes
    ) {
        votingSessionService.openSession(pautaId,  Duration.ofMinutes(durationMinutes));
        FormScreenViewDTO view = viewService.viewResultPauta(pautaId);

       return ResponseEntity.status(HttpStatus.CREATED).body(view);
    }
}
