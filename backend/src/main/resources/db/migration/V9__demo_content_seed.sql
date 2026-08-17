insert into courses (code, title, level, description, status)
values
    ('FR-A1-TRAVEL', 'French A1 Travel Essentials', 'A1', 'Airport, hotel, direction, and restaurant language for first-time travelers in France.', 'PUBLISHED'),
    ('FR-A2-LIFE', 'French A2 Daily Life', 'A2', 'Practical routines for shopping, appointments, transport, and small talk.', 'PUBLISHED'),
    ('FR-B1-CONV', 'French B1 Conversation Workshop', 'B1', 'Opinion, storytelling, and problem-solving practice for intermediate learners.', 'PUBLISHED')
on conflict (code) do nothing;

insert into chapters (course_id, title, description, sort_order)
select c.id, seed.title, seed.description, seed.sort_order
from courses c
join (
    values
        ('FR-A1-DEMO', 'Numbers, Time, and Dates', 'Ask for phone numbers, tell time, and understand dates in simple exchanges.', 3),
        ('FR-A1-DEMO', 'Cafe and Market Basics', 'Order politely, ask prices, and respond to short service questions.', 4),
        ('FR-A1-TRAVEL', 'Airport Arrival', 'Read signs, ask where to go, and answer simple border-control questions.', 1),
        ('FR-A1-TRAVEL', 'Hotel Check-in', 'Confirm a reservation, request room information, and solve small check-in problems.', 2),
        ('FR-A1-TRAVEL', 'Directions in the City', 'Ask for directions and understand left, right, straight ahead, and nearby landmarks.', 3),
        ('FR-A1-TRAVEL', 'Restaurant Survival', 'Reserve a table, order food, ask for water, and pay the bill.', 4),
        ('FR-A2-LIFE', 'At the Market', 'Compare products, ask for quantities, and talk about preferences.', 1),
        ('FR-A2-LIFE', 'Making Appointments', 'Schedule, reschedule, and explain availability for common appointments.', 2),
        ('FR-A2-LIFE', 'Public Transport', 'Buy tickets, understand delays, and ask for platform information.', 3),
        ('FR-B1-CONV', 'Giving Opinions', 'State an opinion, agree, disagree, and support a simple argument.', 1),
        ('FR-B1-CONV', 'Telling a Story', 'Narrate past events with sequence markers and clear context.', 2),
        ('FR-B1-CONV', 'Solving Problems', 'Explain an issue, propose options, and negotiate a practical solution.', 3)
) as seed(course_code, title, description, sort_order) on c.code = seed.course_code
where not exists (
    select 1
    from chapters existing
    where existing.course_id = c.id
      and existing.sort_order = seed.sort_order
);

insert into knowledge_points (chapter_id, code, title, type, description)
select ch.id, seed.code, seed.title, seed.type, seed.description
from chapters ch
join courses c on c.id = ch.course_id
join (
    values
        ('FR-A1-DEMO', 'Numbers, Time, and Dates', 'A1-NUM-01', 'Numbers 0-100', 'vocabulary', 'Recognize and say common numbers for prices, rooms, and phone numbers.'),
        ('FR-A1-DEMO', 'Numbers, Time, and Dates', 'A1-TIME-01', 'Quelle heure est-il ?', 'grammar', 'Ask and answer simple time questions.'),
        ('FR-A1-DEMO', 'Cafe and Market Basics', 'A1-CAFE-01', 'Je voudrais...', 'speaking', 'Order politely with je voudrais and s''il vous plait.'),
        ('FR-A1-DEMO', 'Cafe and Market Basics', 'A1-PRICE-01', 'C''est combien ?', 'speaking', 'Ask for prices and understand short price answers.'),
        ('FR-A1-TRAVEL', 'Airport Arrival', 'A1-TRAVEL-01', 'Ou est... ?', 'speaking', 'Ask where baggage claim, exit, or passport control is.'),
        ('FR-A1-TRAVEL', 'Hotel Check-in', 'A1-HOTEL-01', 'Reservation check-in', 'dialogue', 'Confirm a reservation and give your name at reception.'),
        ('FR-A1-TRAVEL', 'Directions in the City', 'A1-DIR-01', 'A gauche / a droite', 'vocabulary', 'Understand and use basic direction words.'),
        ('FR-A1-TRAVEL', 'Restaurant Survival', 'A1-REST-01', 'Une table pour deux', 'dialogue', 'Ask for a table and order a simple meal.'),
        ('FR-A2-LIFE', 'At the Market', 'A2-MARKET-01', 'Quantities', 'vocabulary', 'Ask for grams, kilos, and pieces at a market.'),
        ('FR-A2-LIFE', 'Making Appointments', 'A2-APPT-01', 'Availability', 'grammar', 'Suggest and reject appointment times politely.'),
        ('FR-A2-LIFE', 'Public Transport', 'A2-TRANS-01', 'Delay announcements', 'listening', 'Understand common transport delay expressions.'),
        ('FR-B1-CONV', 'Giving Opinions', 'B1-OPIN-01', 'Je pense que...', 'speaking', 'Give a clear opinion and one supporting reason.'),
        ('FR-B1-CONV', 'Telling a Story', 'B1-STORY-01', 'Past sequence markers', 'grammar', 'Use d''abord, ensuite, puis, and finalement in a story.'),
        ('FR-B1-CONV', 'Solving Problems', 'B1-PROB-01', 'Proposing solutions', 'speaking', 'Describe a problem and propose practical next steps.')
) as seed(course_code, chapter_title, code, title, type, description)
  on c.code = seed.course_code and ch.title = seed.chapter_title
where not exists (
    select 1
    from knowledge_points existing
    where existing.chapter_id = ch.id
      and existing.code = seed.code
);

insert into documents (course_id, chapter_id, filename, file_type, storage_path, status)
select c.id, ch.id, seed.filename, 'MARKDOWN', seed.storage_path, 'COMPLETED'
from courses c
join chapters ch on ch.course_id = c.id
join (
    values
        ('FR-A1-TRAVEL', 'Airport Arrival', 'travel-airport-arrival.md', 'demo/travel-airport-arrival.md'),
        ('FR-A1-TRAVEL', 'Restaurant Survival', 'travel-restaurant-survival.md', 'demo/travel-restaurant-survival.md'),
        ('FR-A2-LIFE', 'At the Market', 'daily-market-phrases.md', 'demo/daily-market-phrases.md'),
        ('FR-B1-CONV', 'Giving Opinions', 'conversation-opinions.md', 'demo/conversation-opinions.md')
) as seed(course_code, chapter_title, filename, storage_path)
  on c.code = seed.course_code and ch.title = seed.chapter_title
where not exists (
    select 1
    from documents existing
    where existing.course_id = c.id
      and existing.filename = seed.filename
);

insert into document_chunks (document_id, course_id, chapter_id, knowledge_point_id, content, metadata, chunk_index)
select d.id, d.course_id, d.chapter_id, kp.id, seed.content, seed.metadata::jsonb, seed.chunk_index
from documents d
join chapters ch on ch.id = d.chapter_id
join (
    values
        ('travel-airport-arrival.md', 0, 'A1-TRAVEL-01', 'At the airport, learners can ask "Ou est la sortie ?" for the exit and "Ou sont les bagages ?" for baggage claim. Short polite questions are enough for first arrival situations.', '{"section":"Airport Arrival","language":"en","demo":true}'),
        ('travel-airport-arrival.md', 1, 'A1-TRAVEL-01', 'When staff ask for a passport, a learner can answer with "Voici mon passeport" and give a simple travel reason such as "Je suis en vacances".', '{"section":"Passport Control","language":"en","demo":true}'),
        ('travel-restaurant-survival.md', 0, 'A1-REST-01', 'For restaurant survival, learners can say "Une table pour deux, s''il vous plait" and "Je voudrais de l''eau". The polite marker s''il vous plait should be included.', '{"section":"Restaurant Survival","language":"en","demo":true}'),
        ('daily-market-phrases.md', 0, 'A2-MARKET-01', 'At a market, learners ask for quantities with "Je voudrais cinq cents grammes de tomates" or "un kilo de pommes". They can compare with "C''est moins cher".', '{"section":"At the Market","language":"en","demo":true}'),
        ('conversation-opinions.md', 0, 'B1-OPIN-01', 'To give an opinion, learners can use "Je pense que", "A mon avis", and "Je ne suis pas d''accord parce que". A complete answer includes one reason.', '{"section":"Giving Opinions","language":"en","demo":true}')
) as seed(filename, chunk_index, knowledge_code, content, metadata)
  on d.filename = seed.filename
left join knowledge_points kp on kp.chapter_id = ch.id and kp.code = seed.knowledge_code
where not exists (
    select 1
    from document_chunks existing
    where existing.document_id = d.id
      and existing.chunk_index = seed.chunk_index
);
