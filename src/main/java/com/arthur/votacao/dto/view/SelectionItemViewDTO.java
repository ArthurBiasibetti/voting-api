package com.arthur.votacao.dto.view;

import java.util.Map;

public record SelectionItemViewDTO(
        String texto,
        String url,
        Map<String, Object> body
) {
}
