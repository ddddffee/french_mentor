create table documents (
    id bigserial primary key,
    course_id bigint not null,
    chapter_id bigint,
    filename varchar(255) not null,
    file_type varchar(30) not null,
    storage_path varchar(1024) not null,
    status varchar(30) not null,
    error_message text,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),
    constraint fk_documents_course foreign key (course_id) references courses (id) on delete cascade,
    constraint fk_documents_chapter foreign key (chapter_id) references chapters (id) on delete set null
);

create table document_chunks (
    id bigserial primary key,
    document_id bigint not null,
    course_id bigint not null,
    chapter_id bigint,
    knowledge_point_id bigint,
    content text not null,
    metadata jsonb not null,
    embedding vector,
    chunk_index integer not null,
    created_at timestamp with time zone not null default now(),
    constraint fk_document_chunks_document foreign key (document_id) references documents (id) on delete cascade,
    constraint fk_document_chunks_course foreign key (course_id) references courses (id) on delete cascade,
    constraint fk_document_chunks_chapter foreign key (chapter_id) references chapters (id) on delete set null,
    constraint fk_document_chunks_knowledge_point foreign key (knowledge_point_id) references knowledge_points (id) on delete set null,
    constraint uk_document_chunks_document_index unique (document_id, chunk_index)
);

create index idx_documents_course_chapter_status on documents (course_id, chapter_id, status);
create index idx_document_chunks_document_index on document_chunks (document_id, chunk_index);
create index idx_document_chunks_course_chapter on document_chunks (course_id, chapter_id);
