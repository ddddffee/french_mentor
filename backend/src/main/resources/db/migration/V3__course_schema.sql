create table courses (
    id bigserial primary key,
    code varchar(50) not null,
    title varchar(255) not null,
    level varchar(20) not null,
    description text,
    status varchar(30) not null default 'PUBLISHED',
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),
    constraint uk_courses_code unique (code)
);

create table chapters (
    id bigserial primary key,
    course_id bigint not null,
    title varchar(255) not null,
    description text,
    sort_order integer not null,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),
    constraint fk_chapters_course foreign key (course_id) references courses (id) on delete cascade
);

create table knowledge_points (
    id bigserial primary key,
    chapter_id bigint not null,
    code varchar(80) not null,
    title varchar(255) not null,
    type varchar(50) not null,
    description text,
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now(),
    constraint fk_knowledge_points_chapter foreign key (chapter_id) references chapters (id) on delete cascade,
    constraint uk_knowledge_points_chapter_code unique (chapter_id, code)
);

create index idx_courses_code on courses (code);
create index idx_chapters_course_sort_order on chapters (course_id, sort_order);
create index idx_knowledge_points_chapter_code on knowledge_points (chapter_id, code);

insert into courses (code, title, level, description, status)
values
    ('FR-A1-DEMO', 'French A1 Foundations', 'A1', 'A demo course for basic French greetings, classroom language, and daily introductions.', 'PUBLISHED')
on conflict (code) do nothing;

insert into chapters (course_id, title, description, sort_order)
select id, 'Greetings and Introductions', 'Learn to greet people, introduce yourself, and ask simple personal questions.', 1
from courses
where code = 'FR-A1-DEMO'
  and not exists (
      select 1 from chapters c where c.course_id = courses.id and c.sort_order = 1
  );

insert into chapters (course_id, title, description, sort_order)
select id, 'Classroom French', 'Understand common classroom instructions and learning routines.', 2
from courses
where code = 'FR-A1-DEMO'
  and not exists (
      select 1 from chapters c where c.course_id = courses.id and c.sort_order = 2
  );

insert into knowledge_points (chapter_id, code, title, type, description)
select id, 'A1-GREET-01', 'Bonjour / Salut', 'vocabulary', 'Choose formal and informal greetings in context.'
from chapters
where title = 'Greetings and Introductions'
  and not exists (
      select 1 from knowledge_points kp where kp.chapter_id = chapters.id and kp.code = 'A1-GREET-01'
  );

insert into knowledge_points (chapter_id, code, title, type, description)
select id, 'A1-INTRO-01', 'Je m''appelle...', 'grammar', 'Introduce your name with a simple sentence pattern.'
from chapters
where title = 'Greetings and Introductions'
  and not exists (
      select 1 from knowledge_points kp where kp.chapter_id = chapters.id and kp.code = 'A1-INTRO-01'
  );

insert into knowledge_points (chapter_id, code, title, type, description)
select id, 'A1-CLASS-01', 'Ecoutez et repetez', 'listening', 'Recognize basic classroom instructions.'
from chapters
where title = 'Classroom French'
  and not exists (
      select 1 from knowledge_points kp where kp.chapter_id = chapters.id and kp.code = 'A1-CLASS-01'
  );
