create table learning_records (
    id bigserial primary key,
    user_id bigint not null references users(id),
    practice_session_id bigint not null references practice_sessions(id),
    course_id bigint not null references courses(id),
    chapter_id bigint references chapters(id),
    score integer not null,
    summary text not null,
    duration_seconds integer not null default 0,
    created_at timestamp with time zone not null default now(),
    constraint uk_learning_records_practice_session unique (practice_session_id)
);

create table mistakes (
    id bigserial primary key,
    user_id bigint not null references users(id),
    learning_record_id bigint not null references learning_records(id) on delete cascade,
    knowledge_point_id bigint references knowledge_points(id),
    error_type varchar(80) not null,
    original_text text,
    correct_text text,
    explanation text not null,
    created_at timestamp with time zone not null default now()
);

create index idx_learning_records_user_created on learning_records(user_id, created_at desc);
create index idx_mistakes_user_knowledge_point on mistakes(user_id, knowledge_point_id);
