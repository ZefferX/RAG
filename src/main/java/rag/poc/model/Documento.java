package rag.poc.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(name = "spring_ai_documentos")
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "text")
    private String content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    // CORRECCIÓN: Añadido @JdbcTypeCode para ayudar a Hibernate
    @JdbcTypeCode(SqlTypes.OTHER)
    @Column(columnDefinition = "vector(1536)")
    private String embedding;

    // --- MÉTODOS GETTERS Y SETTERS ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public String getEmbedding() {
        return embedding;
    }

    public void setEmbedding(String embedding) {
        this.embedding = embedding;
    }

    // --- TU MÉTODO HELPER (SE MANTIENE IGUAL) ---

    public void setEmbeddingFromArray(float[] embeddingArray) {
        if (embeddingArray == null) {
            this.embedding = null;
            return;
        }

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embeddingArray.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(embeddingArray[i]);
        }
        sb.append("]");
        this.embedding = sb.toString();
    }
}
