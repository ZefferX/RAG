package rag.poc.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import rag.poc.service.RagService;

@RestController
public class RagController {
    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/upload")
    public void upload(@RequestBody String texto) {
        ragService.guardarTexto(texto);
    }

    @PostMapping("/query")
    public String query(@RequestBody String pregunta) {
        return ragService.responderPregunta(pregunta);
}
}