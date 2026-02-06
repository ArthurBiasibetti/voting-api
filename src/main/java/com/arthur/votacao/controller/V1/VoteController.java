package com.arthur.votacao.controller.V1;

import com.arthur.votacao.dto.request.VoteRequestDTO;
import com.arthur.votacao.dto.view.FormScreenViewDTO;
import com.arthur.votacao.infrastructure.exception.ErrorResponse;
import com.arthur.votacao.service.ViewService;
import com.arthur.votacao.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
@Tag(name = "Votes", description = "Endpoints to register votes")
public class VoteController {
    private final VoteService voteService;
    private final ViewService viewService;

    @Operation(summary = "Register a vote in a session")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Vote registered successfully"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request / business rule violation - BUSINESS_ERROR",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Session not found - RESOURCE_NOT_FOUND",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Associate already voted in this session - BUSINESS_ERROR",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping("/{pautaId}/votes")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<FormScreenViewDTO> vote(
            @PathVariable Long pautaId,
            @Valid @RequestBody VoteRequestDTO request
    ) {
        voteService.vote(pautaId, request);
        FormScreenViewDTO response = viewService.viewVotePauta(pautaId);

        return  ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
