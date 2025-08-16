package rag.poc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rag.poc.model.Documento;

import java.util.List;

public interface DocumentoJpaRepository extends JpaRepository<Documento, Long> {

    @Query(value = """
        SELECT * FROM spring_ai_documentos
        ORDER BY embedding <-> CAST(:vector AS vector)
        LIMIT :k
        """, nativeQuery = true)
    List<Documento> buscarSimilares(@Param("vector") String vector, @Param("k")int k);
}