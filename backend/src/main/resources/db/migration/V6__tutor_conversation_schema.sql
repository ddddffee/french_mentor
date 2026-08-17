create table conversations (
    id bigserial primary key,
    user_id bigint not null,
    course_id bigint not null,
    chapter_id bigint,
    status varchar(30) not null default 'ACTIVE',
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),
    constraint fk_conversations_user foreign key (user_id) references users (id) on delete cascade,
    constraint fk_conversations_course foreign key (course_id) references courses (id) on delete cascade,
    constraint fk_conversations_chapter foreign key (chapter_id) references chapters (id) on delete set null
);

create table messages (
    id bigserial primary key,
    conversation_id bigint not null,
    role varchar(30) not null,
    content text not null,
    metadata jsonb not null default '{}'::jsonb,
    created_at timestamp with time zone not null default now(),
    constraint fk_messages_conversation foreign key (conversation_id) references conversations (id) on delete cascade
);

create index idx_conversations_user_updated_at on conversations (user_id, updated_at desc);
create index idx_messages_conversation_created_at on messages (conversation_id, created_at);
