package com.arthur.votacao.dto.view;

import java.util.List;

public record SelectionScreenViewDTO(
        String tipo,
        String titulo,
        List<SelectionItemViewDTO> itens
) {
    public SelectionScreenViewDTO(
            String title,
            List<SelectionItemViewDTO> items
    ) {
        this("SELECAO", title, items);
    }
}
