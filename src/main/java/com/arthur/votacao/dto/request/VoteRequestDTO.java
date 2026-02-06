package com.arthur.votacao.dto.request;

import com.arthur.votacao.enums.VoteValueEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VoteRequestDTO(
        @NotBlank
        @Pattern(regexp = "\\d+", message = "CPF should have only numbers")
        @Size(min = 11, max = 11, message = "CPF should have size of 11 ")
        String associateCpf,
        VoteValueEnum vote
) {

}
