alter table document_chunks
    add column embedding_status varchar(30) not null default 'PENDING',
    add column embedding_model varchar(120);

alter table document_chunks
    alter column embedding type vector(1024);

create index idx_document_chunks_embedding_status on document_chunks (embedding_status);
create index idx_document_chunks_embedding_hnsw
    on document_chunks using hnsw (embedding vector_cosine_ops)
    where embedding is not null;
