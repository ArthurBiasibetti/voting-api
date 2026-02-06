package com.arthur.votacao.dto.view;

public record TextItemViewDTO(
    String tipo,
    String texto
) implements FormItemView {
    public TextItemViewDTO(String text){
        this("TEXTO", text);
    }
}
