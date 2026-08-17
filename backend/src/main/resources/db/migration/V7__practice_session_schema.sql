create table practice_sessions (
    id bigserial primary key,
    user_id bigint not null references users(id),
    course_id bigint not null references courses(id),
    chapter_id bigint references chapters(id),
    scenario_code varchar(80) not null,
    state varchar(30) not null,
    score integer,
    current_step integer not null default 0,
    attempt_count integer not null default 0,
    started_at timestamp with time zone not null default now(),
    ended_at timestamp with time zone,
    created_at timestamp with time zone not null default now()
);

create table practice_messages (
    id bigserial primary key,
    practice_session_id bigint not null references practice_sessions(id) on delete cascade,
    role varchar(30) not null,
    content text not null,
    state varchar(30) not null,
    metadata jsonb not null default '{}'::jsonb,
    created_at timestamp with time zone not null default now()
);

create table evaluations (
    id bigserial primary key,
    practice_session_id bigint not null references practice_sessions(id) on delete cascade,
    practice_message_id bigint not null references practice_messages(id) on delete cascade,
    correct boolean not null,
    score integer not null,
    errors jsonb not null default '[]'::jsonb,
    knowledge_points jsonb not null default '[]'::jsonb,
    feedback text not null,
    next_action varchar(30) not null,
    hint_level integer not null default 0,
    raw_output jsonb not null default '{}'::jsonb,
    created_at timestamp with time zone not null default now()
);

create index idx_practice_sessions_user_created on practice_sessions(user_id, created_at desc);
create index idx_practice_messages_session_created on practice_messages(practice_session_id, created_at);
create index idx_evaluations_session_created on evaluations(practice_session_id, created_at);
