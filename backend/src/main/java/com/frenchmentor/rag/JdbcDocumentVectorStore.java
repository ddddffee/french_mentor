package com.frenchmentor.rag;

import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Repository
@Profile("!test")
public class JdbcDocumentVectorStore implements DocumentVectorStore {
    private final JdbcTemplate jdbcTemplate;

    public JdbcDocumentVectorStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void updateEmbedding(Long chunkId, List<Double> vector, String model) {
        jdbcTemplate.update("""
                        update document_chunks
                        set embedding = cast(? as vector),
                            embedding_model = ?,
                            embedding_status = 'EMBEDDED'
                        where id = ?
                        """,
                vectorLiteral(vector), model, chunkId);
    }

    @Override
    public List<DocumentVectorSearchResult> search(Long courseId, Long chapterId, List<Double> queryVector, int topK, double threshold) {
        String sql = """
                select dc.id as chunk_id,
                       dc.document_id,
                       c.title as chapter_title,
                       nullif(dc.metadata ->> 'page', '')::int as page,
                       dc.metadata ->> 'section' as section,
                       dc.content,
                       1 - (dc.embedding <=> cast(? as vector)) as similarity
                from document_chunks dc
                left join chapters c on c.id = dc.chapter_id
                where dc.course_id = ?
                  and (cast(? as bigint) is null or dc.chapter_id = cast(? as bigint))
                  and dc.embedding is not null
                  and dc.embedding_status = 'EMBEDDED'
                  and 1 - (dc.embedding <=> cast(? as vector)) >= ?
                order by dc.embedding <=> cast(? as vector)
                limit ?
                """;
        String vector = vectorLiteral(queryVector);
        return jdbcTemplate.query(sql, this::mapResult, vector, courseId, chapterId, chapterId, vector, threshold, vector, topK);
    }

    private DocumentVectorSearchResult mapResult(ResultSet rs, int rowNum) throws SQLException {
        return new DocumentVectorSearchResult(
                rs.getLong("chunk_id"),
                rs.getLong("document_id"),
                rs.getString("chapter_title"),
                (Integer) rs.getObject("page"),
                rs.getString("section"),
                rs.getString("content"),
                rs.getDouble("similarity")
        );
    }

    private String vectorLiteral(List<Double> vector) {
        return vector.stream()
                .map(value -> String.format(Locale.ROOT, "%.10f", value))
                .collect(Collectors.joining(",", "[", "]"));
    }
}
