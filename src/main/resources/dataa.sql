INSERT INTO users (username, first_name, last_name, email, password, role, banned, deleted, profile_image, registration_date, last_login)
VALUES ('admin', 'Jan', 'Kowalski', 'admin@example.com', '{noop}12345678', 'ADMIN', false, false, '/img/default_profile.png', CURRENT_TIMESTAMP, NULL),
('admin2', 'Jan', 'Kowalski', 'admin2@example.com', '{noop}12345678', 'ADMIN', false, false, '/img/default_profile.png', CURRENT_TIMESTAMP, NULL),
('redaktor1', 'Jan', 'Kowalski', 'redaktor1@example.com', '{noop}12345678', 'REDAKTOR', false, false, '/img/default_profile.png', CURRENT_TIMESTAMP, NULL),
('redaktor', 'Jan', 'Kowalski', 'redaktor@example.com', '{noop}12345678', 'REDAKTOR', false, false, '/img/default_profile.png', CURRENT_TIMESTAMP, NULL),
('redaktor2', 'Jan', 'Kowalski', 'redaktor2@example.com', '{noop}12345678', 'REDAKTOR', false, false, '/img/default_profile.png', CURRENT_TIMESTAMP, NULL),
('redaktor3', 'Jan', 'Kowalski', 'redaktor3@example.com', '{noop}12345678', 'REDAKTOR', false, false, '/img/default_profile.png', CURRENT_TIMESTAMP, NULL),
('banned1', 'Jan', 'Kowalski', 'banned1@example.com', '{noop}12345678', 'REDAKTOR', true, false, '/img/default_profile.png', CURRENT_TIMESTAMP, NULL),
('deleted1', 'Jan', 'Kowalski', 'deleted1@example.com', '{noop}12345678', 'REDAKTOR', false, true, '/img/default_profile.png', CURRENT_TIMESTAMP, NULL),
('test1', 'Jan', 'Kowalski', 'test1@example.com', '{noop}12345678', 'REDAKTOR', true, true, '/img/default_profile.png', CURRENT_TIMESTAMP, NULL);

-- Dodanie sekcji
INSERT INTO sections (name, slug, sort_order, created_at, updated_at, user_id)
VALUES
('Edukacja', 'edukacja', 1, CURRENT_TIMESTAMP, NULL, 1),
('Zdrowie', 'zdrowie', 2, CURRENT_TIMESTAMP, NULL, 1);


-- Podsekcje dla Edukacja
INSERT INTO subsections (name, slug, sort_order, created_at, updated_at, section_id, user_id)
VALUES
('Szkoły podstawowe', 'szkoly-podstawowe', 1, CURRENT_TIMESTAMP, NULL, 1, 1),
('Szkoły średnie', 'szkoly-srednie', 2, CURRENT_TIMESTAMP, NULL, 1, 1),
('Uczelnie wyższe', 'uczelnie-wyzsze', 3, CURRENT_TIMESTAMP, NULL, 1, 1);

-- Podsekcje dla Zdrowie
INSERT INTO subsections (name, slug, sort_order, created_at, updated_at, section_id, user_id)
VALUES
('Szpitale', 'szpitale', 1, CURRENT_TIMESTAMP, NULL, 2, 1),
('Przychodnie', 'przychodnie', 2, CURRENT_TIMESTAMP, NULL, 2, 1),
('Programy profilaktyczne', 'programy-profilaktyczne', 3, CURRENT_TIMESTAMP, NULL, 2, 1);

INSERT INTO articles (title, content, published_at, updated_at, status, visible, user_id, subsection_id) VALUES
('Reforma edukacji w klasach 1-3', 'Treść artykułu o reformie edukacji...', '2000-03-15 10:00:00', NULL, 'PUBLISHED', true, 1, 1),
('Nowe podręczniki dla szkół podstawowych', 'Treść o podręcznikach...', '2002-09-01 08:30:00', '2003-01-10 09:00:00', 'PUBLISHED', true, 1, 1),
('Bezpieczeństwo w szkołach', 'Treść o bezpieczeństwie...', '2004-11-20 14:45:00', NULL, 'PUBLISHED', true, 1, 1),
('Programy wspierające uczniów', 'Treść o wsparciu...', '2006-05-10 09:00:00', '2007-06-15 11:30:00', 'PUBLISHED', true, 1, 1),
('Zajęcia pozalekcyjne w podstawówkach', 'Treść o zajęciach...', '2008-02-28 16:20:00', NULL, 'PUBLISHED', true, 1, 1),

('Zmiany w maturze 2025', 'Treść o maturze...', '2025-01-10 12:00:00', NULL, 'PUBLISHED', true, 1, 2),
('Nowe kierunki w liceach', 'Treść o kierunkach...', '2023-09-05 10:15:00', '2024-01-01 08:00:00', 'PUBLISHED', true, 1, 2),
('Wsparcie psychologiczne dla uczniów', 'Treść o wsparciu...', '2021-04-22 13:30:00', NULL, 'PUBLISHED', true, 1, 2),
('Ranking szkół średnich', 'Treść o rankingu...', '2019-06-18 11:00:00', '2020-02-20 10:00:00', 'PUBLISHED', true, 1, 2),
('Programy stypendialne', 'Treść o stypendiach...', '2017-12-01 09:45:00', NULL, 'PUBLISHED', true, 1, 2),

('Rekrutacja na studia 2025/2026', 'Treść o rekrutacji...', '2024-07-01 08:00:00', NULL, 'PUBLISHED', true, 1, 3),
('Nowe kierunki na uczelniach', 'Treść o nowych kierunkach...', '2022-03-15 10:30:00', NULL, 'PUBLISHED', true, 1, 3),
('Program Erasmus+', 'Treść o Erasmusie...', '2020-10-10 14:00:00', '2021-01-05 12:00:00', 'PUBLISHED', true, 1, 3),
('Wsparcie dla studentów z Ukrainy', 'Treść o wsparciu...', '2018-05-05 09:15:00', NULL, 'PUBLISHED', true, 1, 3),
('Ranking uczelni w Polsce', 'Treść o rankingu...', '2016-01-20 17:45:00', '2016-12-01 08:30:00', 'PUBLISHED', true, 1, 3),

('Modernizacja szpitali powiatowych', 'Treść o modernizacji...', '2014-08-12 11:00:00', NULL, 'PUBLISHED', true, 1, 4),
('Nowe oddziały ratunkowe', 'Treść o SOR...', '2012-04-01 15:30:00', '2013-03-10 10:00:00', 'PUBLISHED', true, 1, 4),
('Szpitale a pandemia', 'Treść o pandemii...', '2010-11-25 09:00:00', NULL, 'PUBLISHED', true, 1, 4),
('Zatrudnienie lekarzy specjalistów', 'Treść o kadrach...', '2008-06-30 13:45:00', NULL, 'PUBLISHED', true, 1, 4),
('Inwestycje w sprzęt medyczny', 'Treść o sprzęcie...', '2006-02-14 10:20:00', '2006-12-01 09:00:00', 'PUBLISHED', true, 1, 4),

('Nowe przychodnie w regionie', 'Treść o nowych placówkach...', '2004-09-09 08:00:00', NULL, 'PUBLISHED', true, 1, 5),
('E-rejestracja pacjentów', 'Treść o systemie...', '2002-05-01 12:30:00', NULL, 'PUBLISHED', true, 1, 5),
('Programy profilaktyczne w przychodniach', 'Treść o programach...', '2000-01-01 09:00:00', '2001-01-01 09:00:00', 'PUBLISHED', true, 1, 5),
('Dostępność lekarzy rodzinnych', 'Treść o dostępności...', '2013-03-03 14:30:00', NULL, 'PUBLISHED', true, 1, 5),
('Badania przesiewowe', 'Treść o badaniach...', '2015-07-07 16:00:00', '2016-01-01 08:00:00', 'PUBLISHED', true, 1, 5),

('Profilaktyka raka piersi', 'Treść o programie...', '2017-10-10 11:15:00', NULL, 'PUBLISHED', true, 1, 6),
('Szczepienia przeciw grypie', 'Treść o szczepieniach...', '2019-12-12 08:45:00', NULL, 'PUBLISHED', true, 1, 6),
('Program 40+', 'Treść o badaniach...', '2021-06-06 10:00:00', '2022-01-01 10:00:00', 'PUBLISHED', true, 1, 6),
('Edukacja zdrowotna w szkołach', 'Treść o edukacji...', '2023-02-02 09:30:00', NULL, 'PUBLISHED', true, 1, 6),
('Profilaktyka chorób serca', 'Treść o sercu...', '2025-04-04 13:00:00', NULL, 'PUBLISHED', true, 1, 6),



('Projekt nowej podstawy programowej', 'Treść robocza...', '2024-01-01 08:00:00', NULL, 'DRAFT', true, 1, 1),
('Zmiany w organizacji roku szkolnego', 'Treść robocza...', '2023-06-15 10:00:00', NULL, 'DRAFT', true, 1, 1),
('Historia reform edukacyjnych', 'Treść archiwalna...', '2010-03-10 09:00:00', '2011-01-01 12:00:00', 'ARCHIVED', true, 1, 1),
('Wspomnienia nauczycieli', 'Treść archiwalna...', '2005-09-01 08:00:00', NULL, 'ARCHIVED', true, 1, 1),
('Testowy artykuł ukryty 1', 'Treść ukryta...', '2022-05-01 09:00:00', NULL, 'PUBLISHED', false, 1, 1),
('Testowy artykuł ukryty 2', 'Treść ukryta...', '2021-11-11 11:11:00', NULL, 'PUBLISHED', false, 1, 1),

('Nowe zasady oceniania', 'Treść robocza...', '2023-03-01 10:00:00', NULL, 'DRAFT', true, 1, 2),
('Zmiany w egzaminach próbnych', 'Treść robocza...', '2022-10-10 08:30:00', NULL, 'DRAFT', true, 1, 2),
('Historia liceów w Polsce', 'Treść archiwalna...', '2009-04-04 14:00:00', NULL, 'ARCHIVED', true, 1, 2),
('Reforma z 2005 roku', 'Treść archiwalna...', '2005-01-01 12:00:00', NULL, 'ARCHIVED', true, 1, 2),
('Testowy artykuł ukryty 3', 'Treść ukryta...', '2020-06-06 10:00:00', NULL, 'PUBLISHED', false, 1, 2),
('Testowy artykuł ukryty 4', 'Treść ukryta...', '2019-09-09 09:00:00', NULL, 'PUBLISHED', false, 1, 2),

('Zmiany w systemie rekrutacji', 'Treść robocza...', '2024-02-02 08:00:00', NULL, 'DRAFT', true, 1, 3),
('Nowe zasady stypendialne', 'Treść robocza...', '2023-07-07 10:00:00', NULL, 'DRAFT', true, 1, 3),
('Historia uniwersytetów', 'Treść archiwalna...', '2008-08-08 08:00:00', NULL, 'ARCHIVED', true, 1, 3),
('Reforma szkolnictwa wyższego 2012', 'Treść archiwalna...', '2012-01-01 09:00:00', NULL, 'ARCHIVED', true, 1, 3),
('Testowy artykuł ukryty 5', 'Treść ukryta...', '2020-03-03 10:00:00', NULL, 'PUBLISHED', false, 1, 3),
('Testowy artykuł ukryty 6', 'Treść ukryta...', '2018-12-12 12:00:00', NULL, 'PUBLISHED', false, 1, 3),

('Nowe procedury medyczne', 'Treść robocza...', '2022-01-01 08:00:00', NULL, 'DRAFT', true, 1, 4),
('Zmiany w zarządzaniu szpitalami', 'Treść robocza...', '2021-05-05 10:00:00', NULL, 'DRAFT', true, 1, 4),
('Historia szpitalnictwa', 'Treść archiwalna...', '2007-07-07 07:00:00', NULL, 'ARCHIVED', true, 1, 4),
('Reforma z 2003 roku', 'Treść archiwalna...', '2003-03-03 09:00:00', NULL, 'ARCHIVED', true, 1, 4),
('Testowy artykuł ukryty 7', 'Treść ukryta...', '2019-01-01 08:00:00', NULL, 'PUBLISHED', false, 1, 4),
('Testowy artykuł ukryty 8', 'Treść ukryta...', '2017-07-07 10:00:00', NULL, 'PUBLISHED', false, 1, 4),

('Nowe zasady rejestracji', 'Treść robocza...', '2023-04-04 08:00:00', NULL, 'DRAFT', true, 1, 5),
('Zmiany w dostępności usług', 'Treść robocza...', '2022-08-08 10:00:00', NULL, 'DRAFT', true, 1, 5),
('Historia przychodni w regionie', 'Treść archiwalna...', '2006-06-06 06:00:00', NULL, 'ARCHIVED', true, 1, 5),
('Reforma z 2001 roku', 'Treść archiwalna...', '2001-01-01 09:00:00', NULL, 'ARCHIVED', true, 1, 5),
('Testowy artykuł ukryty 9', 'Treść ukryta...', '2016-06-06 10:00:00', NULL, 'PUBLISHED', false, 1, 5),
('Testowy artykuł ukryty 10', 'Treść ukryta...', '2014-04-04 08:00:00', NULL, 'PUBLISHED', false, 1, 5),

('Nowe kampanie informacyjne', 'Treść robocza...', '2023-05-05 08:00:00', NULL, 'DRAFT', true, 1, 6),
('Zmiany w programach 40+', 'Treść robocza...', '2022-09-09 10:00:00', NULL, 'DRAFT', true, 1, 6),
('Historia profilaktyki zdrowotnej', 'Treść archiwalna...', '2004-04-04 04:00:00', NULL, 'ARCHIVED', true, 1, 6),
('Reforma z 2000 roku', 'Treść archiwalna...', '2000-01-01 08:00:00', NULL, 'ARCHIVED', true, 1, 6),
('Testowy artykuł ukryty 11', 'Treść ukryta...', '2015-05-05 10:00:00', NULL, 'PUBLISHED', false, 1, 6),
('Testowy artykuł ukryty 12', 'Treść ukryta...', '2013-03-03 09:00:00', NULL, 'PUBLISHED', false, 1, 6),


('Ukryty artykuł o podstawówkach 1', 'Treść ukryta...', '2023-01-01 10:00:00', NULL, 'PUBLISHED', false, 1, 1),
('Ukryty artykuł o podstawówkach 2', 'Treść ukryta...', '2022-06-15 09:30:00', NULL, 'PUBLISHED', false, 1, 1),

('Ukryty artykuł o liceach 1', 'Treść ukryta...', '2021-03-10 08:00:00', NULL, 'PUBLISHED', false, 1, 2),
('Ukryty artykuł o liceach 2', 'Treść ukryta...', '2020-11-20 14:00:00', NULL, 'PUBLISHED', false, 1, 2),

('Ukryty artykuł o uczelniach 1', 'Treść ukryta...', '2019-09-01 12:00:00', NULL, 'PUBLISHED', false, 1, 3),
('Ukryty artykuł o uczelniach 2', 'Treść ukryta...', '2018-02-28 16:45:00', NULL, 'PUBLISHED', false, 1, 3),

('Ukryty artykuł o szpitalach 1', 'Treść ukryta...', '2017-07-07 10:00:00', NULL, 'PUBLISHED', false, 1, 4),
('Ukryty artykuł o szpitalach 2', 'Treść ukryta...', '2016-05-05 09:00:00', NULL, 'PUBLISHED', false, 1, 4),

('Ukryty artykuł o przychodniach 1', 'Treść ukryta...', '2015-04-04 08:30:00', NULL, 'PUBLISHED', false, 1, 5),
('Ukryty artykuł o przychodniach 2', 'Treść ukryta...', '2014-01-01 11:15:00', NULL, 'PUBLISHED', false, 1, 5),

('Ukryty artykuł o profilaktyce 1', 'Treść ukryta...', '2013-03-03 09:00:00', NULL, 'PUBLISHED', false, 1, 6),
('Ukryty artykuł o profilaktyce 2', 'Treść ukryta...', '2012-08-08 10:30:00', NULL, 'PUBLISHED', false, 1, 6);



-- Dokumenty przypisane do artykułów 1–30 z losowymi datami utworzenia
INSERT INTO documents (file_name, file_type, storage_path, uploaded_at, article_id) VALUES
('1.txt', 'text/plain', '/uploads/1.txt', '2001-05-12 10:23:00', 1),
('2.txt', 'text/plain', '/uploads/2.txt', '2003-11-07 14:12:00', 2),
('3.txt', 'text/plain', '/uploads/3.txt', '2005-02-19 09:45:00', 3),
('4.txt', 'text/plain', '/uploads/4.txt', '2007-08-23 16:30:00', 4),
('5.txt', 'text/plain', '/uploads/5.txt', '2008-01-15 12:10:00', 5),
('6.txt', 'text/plain', '/uploads/6.txt', '2010-06-30 08:55:00', 6),
('7.txt', 'text/plain', '/uploads/7.txt', '2011-09-17 18:45:00', 7),
('8.txt', 'text/plain', '/uploads/8.txt', '2012-12-25 11:20:00', 8),
('9.txt', 'text/plain', '/uploads/9.txt', '2014-03-05 14:50:00', 9),
('10.txt', 'text/plain', '/uploads/10.txt', '2015-07-21 09:35:00', 10),
('11.txt', 'text/plain', '/uploads/11.txt', '2016-10-02 17:15:00', 11),
('12.txt', 'text/plain', '/uploads/12.txt', '2017-04-12 08:05:00', 12),
('13.txt', 'text/plain', '/uploads/13.txt', '2018-01-30 13:40:00', 13),
('14.txt', 'text/plain', '/uploads/14.txt', '2019-05-19 15:25:00', 14),
('15.txt', 'text/plain', '/uploads/15.txt', '2020-08-11 10:55:00', 15),
('16.txt', 'text/plain', '/uploads/16.txt', '2021-03-27 12:30:00', 16),
('17.txt', 'text/plain', '/uploads/17.txt', '2022-11-14 09:10:00', 17),
('18.txt', 'text/plain', '/uploads/18.txt', '2023-01-05 16:45:00', 18),
('19.txt', 'text/plain', '/uploads/19.txt', '2024-06-18 14:05:00', 19),
('20.txt', 'text/plain', '/uploads/20.txt', '2025-02-09 11:50:00', 20),
('21.txt', 'text/plain', '/uploads/21.txt', '2002-07-22 08:30:00', 21),
('22.txt', 'text/plain', '/uploads/22.txt', '2004-09-13 17:15:00', 22),
('23.txt', 'text/plain', '/uploads/23.txt', '2006-12-01 12:40:00', 23),
('24.txt', 'text/plain', '/uploads/24.txt', '2009-04-08 09:20:00', 24),
('25.txt', 'text/plain', '/uploads/25.txt', '2011-11-27 14:55:00', 25),
('26.txt', 'text/plain', '/uploads/26.txt', '2013-03-16 10:10:00', 26),
('27.txt', 'text/plain', '/uploads/27.txt', '2015-08-05 13:35:00', 27),
('28.txt', 'text/plain', '/uploads/28.txt', '2017-10-23 16:20:00', 28),
('29.txt', 'text/plain', '/uploads/29.txt', '2019-06-11 08:45:00', 29),
('30.txt', 'text/plain', '/uploads/30.txt', '2021-12-30 15:55:00', 30),

('1.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/1.docx', '2001-06-14 09:15:00', 1),
('2.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/2.docx', '2003-02-21 12:45:00', 2),
('3.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/3.docx', '2005-07-09 14:30:00', 3),
('4.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/4.docx', '2007-11-18 16:10:00', 4),
('5.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/5.docx', '2008-05-06 10:55:00', 5),
('6.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/6.docx', '2010-08-12 13:40:00', 6),
('7.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/7.docx', '2011-01-23 09:25:00', 7),
('8.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/8.docx', '2012-03-30 11:50:00', 8),
('9.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/9.docx', '2014-07-21 08:10:00', 9),
('10.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/10.docx', '2015-11-05 15:20:00', 10),
('11.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/11.docx', '2016-02-14 12:35:00', 11),
('12.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/12.docx', '2017-06-28 14:50:00', 12),
('13.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/13.docx', '2018-09-19 10:15:00', 13),
('14.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/14.docx', '2019-12-07 13:40:00', 14),
('15.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/15.docx', '2020-03-25 16:05:00', 15),
('16.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/16.docx', '2021-05-14 09:50:00', 16),
('17.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/17.docx', '2022-08-09 11:20:00', 17),
('18.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/18.docx', '2023-04-18 14:35:00', 18),
('19.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/19.docx', '2024-01-27 08:45:00', 19),
('20.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/20.docx', '2025-06-02 13:10:00', 20),
('21.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/21.docx', '2002-03-11 12:30:00', 21),
('22.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/22.docx', '2004-05-29 14:55:00', 22),
('23.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/23.docx', '2006-09-16 09:10:00', 23),
('24.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/24.docx', '2009-02-23 11:25:00', 24),
('25.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/25.docx', '2011-06-10 15:40:00', 25),
('26.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/26.docx', '2013-10-01 10:05:00', 26),
('27.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/27.docx', '2015-12-19 13:30:00', 27),
('28.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/28.docx', '2017-07-07 16:15:00', 28),
('29.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/29.docx', '2019-03-21 09:50:00', 29),
('30.docx', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', '/uploads/30.docx', '2021-08-30 12:20:00', 30);


INSERT INTO home_page_content (content, updated_at) VALUES (
'<h3 class="mb-4 text-center">Szanowni Państwo!</h3>
<p>
    Witamy w <strong>Biuletynie Informacji Publicznej Instytucji XYZ</strong>.
    Strona została przygotowana w celu zapewnienia powszechnego dostępu do informacji publicznej,
    zgodnie z obowiązującymi przepisami prawa.
</p>
<p>
    W Biuletynie znajdą Państwo aktualne informacje dotyczące działalności Instytucji XYZ,
    w tym dane organizacyjne, akty prawne, ogłoszenia oraz inne istotne dokumenty.
</p>
<p>
    Serwis został zaprojektowany z myślą o przejrzystości i wygodzie użytkownika,
    umożliwiając szybkie wyszukiwanie oraz intuicyjną nawigację.
</p>
<p>
    Strona została wykonana z wykorzystaniem nowoczesnych technologii,
    takich jak <strong>Java</strong>, <strong>Spring Boot</strong> oraz <strong>Thymeleaf</strong>,
    co zapewnia jej stabilność, bezpieczeństwo i dostępność.
</p>',
NOW()
);
