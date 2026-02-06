package com.arthur.votacao.dto.view;

import java.util.List;

public record FormScreenViewDTO(
        String tipo,
        String titulo,
        List<FormItemView> itens,
        ButtonViewDTO botaoOk,
        ButtonViewDTO botaoCancelar
) {
    public FormScreenViewDTO(
            String title,
            List<FormItemView> items,
            ButtonViewDTO okButton,
            ButtonViewDTO cancelButton
    ) {
        this("FORMULARIO", title, items, okButton, cancelButton);
    }

}
