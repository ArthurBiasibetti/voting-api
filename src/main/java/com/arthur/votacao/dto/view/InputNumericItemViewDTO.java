package com.arthur.votacao.dto.view;

public record InputNumericItemViewDTO(
    String tipo,
    String id,
    String titulo,
    Integer valor
) implements FormItemView {
    public InputNumericItemViewDTO(String id, String title, Integer value) {
        this("INPUT_NUMERO", id, title, value);
    }
}
