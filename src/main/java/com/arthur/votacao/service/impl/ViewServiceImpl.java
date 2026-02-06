package com.arthur.votacao.service.impl;

import com.arthur.votacao.dto.view.*;
import com.arthur.votacao.entity.PautaEntity;
import com.arthur.votacao.infrastructure.exception.NotFoundException;
import com.arthur.votacao.service.ViewService;
import com.arthur.votacao.service.PautaResultService;
import com.arthur.votacao.service.PautaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ViewServiceImpl implements ViewService {
    private final PautaService pautaService;

    @Override
    public SelectionScreenViewDTO viewListPautas() {
        List<PautaEntity> pautas = pautaService.findAll();

        List<SelectionItemViewDTO> items = new ArrayList<>(pautas.stream()
                .map(p -> new SelectionItemViewDTO(
                        p.getTitle(),
                        "/v1/view/pautas/resultado",
                        Map.of("pautaId", p.getId())
                ))
                .toList());

        items.add(new SelectionItemViewDTO("Criar nova pauta", "/v1/view/pautas/nova", Map.of()));

        return new SelectionScreenViewDTO("Pautas", items);
    }

    @Override
    public FormScreenViewDTO viewCreatePauta() {
        var items = List.<FormItemView>of(
                new TextItemViewDTO("Preencha os dados abaixo para cadastrar uma nova pauta."),
                new InputTextItemViewDTO("title", "Título", ""),
                new InputTextItemViewDTO("description", "Descrição", "")
        );

        var okButton = new ButtonViewDTO(
                "Criar pauta",
                "/v1/pautas",
                Map.of()
        );

        var cancelButton = new ButtonViewDTO(
                "Cancelar",
                "/v1/view/pautas",
                Map.of()
        );

        return new FormScreenViewDTO("Nova pauta", items, okButton, cancelButton);
    }

    @Override
    @Transactional(readOnly = true)
    public FormScreenViewDTO viewResultPauta(Long pautaId) {
        PautaEntity pautaResult = pautaService.findById(pautaId);
        var isActive = false;
        var session = pautaResult.getSession();
        var results = pautaResult.getResult();
        var items = new ArrayList<FormItemView>();
        ButtonViewDTO okButton = null;

        if (session != null) {
            var totalYes = results != null ? pautaResult.getResult().getTotalYes() : 0;
            var totalNo = results != null ? pautaResult.getResult().getTotalNo() : 0;
            var lastUpdate = results != null ? pautaResult.getResult().getUpdatedAt() : "Sem atualizações";

            isActive = !Objects.equals(session.getTimeRemainingSeconds(), "0");

            items.add(new TextItemViewDTO(isActive ? "Resultado parcial da votação" : "Resultado consolidado da votação"));
            items.add(new TextItemViewDTO("Votação ativa: " + (isActive ? "Sim": "Não")));
            items.add(new TextItemViewDTO("Tempo restante (segundos): " + pautaResult.getSession().getTimeRemainingSeconds()));

            items.add(new TextItemViewDTO("SIM: " + totalYes));
            items.add(new TextItemViewDTO("NÃO: " + totalNo));

            items.add(new TextItemViewDTO("Ultima atualização: " + lastUpdate));

            okButton = new ButtonViewDTO(
                "Votar",
                "/v1/view/pautas/votar",
                    Map.of("pautaId", pautaId)
            );
        } else {
            items.add(new TextItemViewDTO("A sessão de votação para esta pauta ainda não foi iniciada."));
            items.add(new InputNumericItemViewDTO("durationMinutes", "Duração da sessão (minutos)", 1));

            okButton = new ButtonViewDTO(
                    "Abrir sessão de votação",
                    "/v1/pautas/" + pautaResult.getId() + "/sessions",
                    Map.of()
            );
        }

        var cancelButton = new ButtonViewDTO(
                "Voltar",
                "/v1/view/pautas",
                Map.of()
        );

        return new FormScreenViewDTO("### " + pautaResult.getTitle() + " ###", items, okButton, cancelButton);
    }

    @Override
    public FormScreenViewDTO viewVotePauta(Long pautaId) {
        var pauata = pautaService.findById(pautaId);

        if(pauata == null) {
            throw new NotFoundException("Pauta not found with Id: " + pautaId);
        }

        var items = List.<FormItemView>of(
                new TextItemViewDTO("Informe seu CPF e escolha seu voto (SIM/NAO)."),
                new InputTextItemViewDTO("cpf", "CPF", ""),
                new InputTextItemViewDTO("vote", "Voto (SIM/NAO)", "SIM")
        );

        var okButton = new ButtonViewDTO(
                "Confirmar voto",
                "/v1/pautas/" + pautaId  + "/votos",
                Map.of()
        );

        var cancelButton = new ButtonViewDTO(
                "Voltar",
                "/v1/view/pautas/resultado",
                Map.of("pautaId", pautaId)
        );

        return new FormScreenViewDTO("Votar na Pauta - " + pauata.getTitle(), items, okButton, cancelButton);
    }
}
