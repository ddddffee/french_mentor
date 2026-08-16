create table users (
    id bigserial primary key,
    username varchar(50) not null,
    email varchar(255) not null,
    password_hash varchar(255) not null,
    level varchar(20) not null default 'A1',
    role varchar(30) not null default 'LEARNER',
    current_course_id bigint,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),
    constraint uk_users_username unique (username),
    constraint uk_users_email unique (email)
);

create index idx_users_email on users (email);
