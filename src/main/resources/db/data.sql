INSERT INTO users (username, password_hash, role, full_name, phone, email, fee_percent) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN',       'Петър Администраторов', '0888100100', 'admin@biletencentar.bg', NULL),
('org1',  'd086b84163a6de3f31d4686dbeca31ab484c6f832e2c70ab5f2171ccef0cfecf', 'ORGANIZER',   'Иван Петров',           '0888200201', 'ivan.petrov@organizator.bg', NULL),
('org2',  'd086b84163a6de3f31d4686dbeca31ab484c6f832e2c70ab5f2171ccef0cfecf', 'ORGANIZER',   'Елена Димитрова',       '0888200202', 'elena.dimitrova@organizator.bg', NULL),
('dist1', '624bb493061bfc379d7774f53a6e595378a1c59738196574c7e7422620516504', 'DISTRIBUTOR', 'Георги Николов',        '0888300301', 'georgi.nikolov@bileti.bg', 5.00),
('dist2', '624bb493061bfc379d7774f53a6e595378a1c59738196574c7e7422620516504', 'DISTRIBUTOR', 'Десислава Колева',      '0888300302', 'desislava.koleva@bileti.bg', 7.50),
('dist3', '624bb493061bfc379d7774f53a6e595378a1c59738196574c7e7422620516504', 'DISTRIBUTOR', 'Николай Тодоров',       '0888300303', 'nikolay.todorov@bileti.bg', 10.00);

INSERT INTO events (organizer_id, title, event_type, event_date, location, status, max_tickets_per_buyer) VALUES
(2, 'Лятна рок вечер',          'Концерт',  CURRENT_TIMESTAMP + INTERVAL '30 days', 'Зала 1, НДК, София',              'ON_SALE',  4),
(2, 'Хамлет',                   'Театър',   CURRENT_TIMESTAMP + INTERVAL '2 days',  'Народен театър „Иван Вазов“, София', 'ON_SALE',  6),
(3, 'Левски — ЦСКА',            'Спорт',    CURRENT_TIMESTAMP - INTERVAL '10 days', 'Национален стадион „Васил Левски“', 'FINISHED', 10),
(3, 'Фестивал на виното',       'Фестивал', CURRENT_TIMESTAMP + INTERVAL '60 days', 'Античен театър, Пловдив',          'PLANNED',  5);

INSERT INTO seat_categories (event_id, name, seat_count, price) VALUES
(1, 'VIP',        50,   120.00),
(1, 'Партер',     200,  60.00),
(1, 'Балкон',     100,  40.00),
(2, 'Партер',     150,  35.00),
(2, 'Балкон',     80,   25.00),
(3, 'Сектор А',   300,  30.00),
(3, 'Сектор Б',   500,  20.00),
(3, 'VIP ложа',   20,   100.00),
(4, 'Еднодневен', 1000, 50.00),
(4, 'VIP',        100,  150.00);

INSERT INTO distribution_requests (event_id, distributor_id, status) VALUES
(1, 4, 'ACCEPTED'),
(1, 5, 'ACCEPTED'),
(2, 4, 'ACCEPTED'),
(2, 6, 'PENDING'),
(3, 5, 'ACCEPTED'),
(3, 6, 'REJECTED'),
(4, 6, 'PENDING');

INSERT INTO tickets (event_id, seat_category_id, seat_number, distributor_id, buyer_name, buyer_phone, buyer_email, price, sold_at) VALUES
(1, 1, 1,  4, 'Мартин Стоянов',   '0899111001', 'martin.stoyanov@mail.bg', 120.00, CURRENT_TIMESTAMP - INTERVAL '5 days'),
(1, 1, 2,  4, 'Мартин Стоянов',   '0899111001', 'martin.stoyanov@mail.bg', 120.00, CURRENT_TIMESTAMP - INTERVAL '5 days'),
(1, 2, 15, 4, 'Ралица Иванова',   '0899111002', 'ralitsa.ivanova@abv.bg',  60.00,  CURRENT_TIMESTAMP - INTERVAL '4 days'),
(1, 2, 16, 5, 'Кристиан Попов',   '0899111003', NULL,                      60.00,  CURRENT_TIMESTAMP - INTERVAL '3 days'),
(1, 3, 7,  5, 'Габриела Михова',  '0899111004', 'gabriela.mihova@gmail.com', 40.00, CURRENT_TIMESTAMP - INTERVAL '2 days'),
(1, 3, 8,  5, 'Стефан Ангелов',   '0899111005', 'stefan.angelov@mail.bg',  40.00,  CURRENT_TIMESTAMP - INTERVAL '1 day'),
(2, 4, 10, 4, 'Виктория Маринова', '0899111006', 'viktoria.m@abv.bg',      35.00,  CURRENT_TIMESTAMP - INTERVAL '6 days'),
(2, 4, 11, 4, 'Виктория Маринова', '0899111006', 'viktoria.m@abv.bg',      35.00,  CURRENT_TIMESTAMP - INTERVAL '6 days'),
(2, 5, 3,  4, 'Борис Христов',    '0899111007', NULL,                      25.00,  CURRENT_TIMESTAMP - INTERVAL '1 day'),
(3, 6, 101, 5, 'Тодор Василев',   '0899111008', 'todor.vasilev@mail.bg',   30.00,  CURRENT_TIMESTAMP - INTERVAL '15 days'),
(3, 6, 102, 5, 'Йордан Петков',   '0899111009', 'yordan.petkov@abv.bg',    30.00,  CURRENT_TIMESTAMP - INTERVAL '14 days'),
(3, 7, 250, 5, 'Симона Георгиева', '0899111010', 'simona.g@gmail.com',     20.00,  CURRENT_TIMESTAMP - INTERVAL '13 days'),
(3, 8, 5,  5, 'Александър Илиев', '0899111011', 'aleksandar.iliev@mail.bg', 100.00, CURRENT_TIMESTAMP - INTERVAL '12 days');

INSERT INTO ratings (event_id, distributor_id, organizer_id, score, comment) VALUES
(3, 5, 3, 5, 'Отлична работа, всички билети бяха продадени навреме.'),
(1, 4, 2, 4, 'Добри продажби, бърза комуникация.'),
(1, 5, 2, 3, 'Продажбите можеха да бъдат по-активни.');

INSERT INTO notifications (user_id, message, type, is_read) VALUES
(2, 'Нова заявка от разпространител Николай Тодоров за събитие „Хамлет“.', 'NEW_REQUEST', FALSE),
(3, 'Отчет за продажби: за събитие „Левски — ЦСКА“ са продадени 4 билета.', 'SALES_REPORT', TRUE),
(2, 'Събитието „Хамлет“ е след 2 дни, а има много непродадени места.', 'UPCOMING_UNSOLD', FALSE);
