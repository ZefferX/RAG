package rag.poc.service;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import rag.poc.repository.DocumentoJpaRepository;
import rag.poc.model.Documento;

import java.util.ArrayList;
import java.util.List;

@Service
public class RagService {
    private final EmbeddingModel embeddingModel;
    private final ChatModel chatModel;
    private final DocumentoJpaRepository repo;

    public RagService(EmbeddingModel embeddingModel, ChatModel chatModel, DocumentoJpaRepository repo) {
        this.embeddingModel = embeddingModel;
        this.chatModel = chatModel;
        this.repo = repo;
    }


    public void guardarTexto(String textoLargo) {
        List<String> chunks = chunkear(textoLargo);
        for (String chunk : chunks) {
            float[] emb = embeddingModel.embed(chunk);
            Documento documento = new Documento();
            // CORRECCIÓN: Usar setContent en lugar de setContenido
            documento.setContent(chunk);
            documento.setEmbeddingFromArray(emb);  // Usar método helper
            repo.save(documento);
        }
    }


    public String responderPregunta(String pregunta) {
        float[] preguntaEmb = embeddingModel.embed(pregunta);
        String vectorString = convertToVectorString(preguntaEmb);
        List<Documento> documentos = repo.buscarSimilares(vectorString, 5);
        List<String> contextos = documentos.stream()
                // CORRECCIÓN: Usar getContent en lugar de getContenido
                .map(Documento::getContent)
                .toList();
        String prompt = generarPrompt(contextos, pregunta);
        return chatModel.call(new Prompt(prompt)).getResult().getOutput().getText();
    }

    private String convertToVectorString(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(embedding[i]);
        }
        sb.append("]");
        return sb.toString();
    }


    private List<String> chunkear(String texto) {
        List<String> chunks = new ArrayList<>();
        int chunkSize = 500; // Tamaño del chunk en caracteres
        int overlap = 50; // Solapamiento entre chunks

        for (int i = 0; i < texto.length(); i += chunkSize - overlap) {
            int end = Math.min(i + chunkSize, texto.length());
            chunks.add(texto.substring(i, end));
            if (end == texto.length()) break;
        }
        return chunks;
    }

    private String generarPrompt(List<String> contextos, String pregunta) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Basándote en el siguiente contexto, responde la pregunta:\n\n");
        prompt.append("CONTEXTO:\n");
        for (String contexto : contextos) {
            prompt.append("- ").append(contexto).append("\n");
        }
        prompt.append("\nPREGUNTA: ").append(pregunta).append("\n\n");
        prompt.append("RESPUESTA:");
        return prompt.toString();
    }
}
