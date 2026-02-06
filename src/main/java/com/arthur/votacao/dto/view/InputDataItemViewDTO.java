package com.arthur.votacao.dto.view;

public record InputDataItemViewDTO(
    String tipo,
    String id,
    String titulo,
    String valor
) implements FormItemView {
    public InputDataItemViewDTO(String id, String title, String value) {
        this("INPUT_DATA", id, title, value);
    }
}
