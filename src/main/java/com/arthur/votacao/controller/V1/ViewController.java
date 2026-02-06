package com.arthur.votacao.controller.V1;

import com.arthur.votacao.dto.view.FormScreenViewDTO;
import com.arthur.votacao.dto.view.SelectionScreenViewDTO;
import com.arthur.votacao.service.ViewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/view/pautas")
@Tag(name = "Telas da aplicação", description = "Endpoints das views da aplicação")
public class ViewController {
    private final ViewService viewService;

    @PostMapping
    public SelectionScreenViewDTO listPautas() {
        return viewService.viewListPautas();
    }

    @PostMapping("/nova")
    public FormScreenViewDTO createPauta() {
        return viewService.viewCreatePauta();
    }

    @PostMapping("/resultado")
    public FormScreenViewDTO result(@RequestBody Map<String, Long> body) {
        return viewService.viewResultPauta(body.get("pautaId"));
    }

    @PostMapping("/votar")
    public FormScreenViewDTO vote(@RequestBody Map<String, Long> body) {
        return viewService.viewVotePauta(body.get("pautaId"));
    }
}
