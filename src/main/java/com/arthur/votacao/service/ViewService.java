package com.arthur.votacao.service;

import com.arthur.votacao.dto.view.FormScreenViewDTO;
import com.arthur.votacao.dto.view.SelectionScreenViewDTO;

public interface ViewService {
    SelectionScreenViewDTO viewListPautas();

    FormScreenViewDTO viewCreatePauta();

    FormScreenViewDTO viewResultPauta(Long pautaId);

    FormScreenViewDTO viewVotePauta(Long pautaId);
}
