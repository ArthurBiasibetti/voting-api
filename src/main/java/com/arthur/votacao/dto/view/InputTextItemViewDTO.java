package com.arthur.votacao.dto.view;

public record InputTextItemViewDTO(
    String tipo,
    String id,
    String titulo,
    String valor
) implements FormItemView {
    public InputTextItemViewDTO(String id, String title, String value) {
        this("INPUT_TEXTO", id, title, value);
    }
}
