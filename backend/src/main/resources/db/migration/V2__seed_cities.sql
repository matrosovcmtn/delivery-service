-- Only Belgrade and Novi Sad are currently served; the rest are seeded
-- inactive so enabling a new city later is a data change, not a schema change.
insert into city (name, latitude, longitude, active) values
    ('Белград', 44.7866, 20.4489, true),
    ('Нови-Сад', 45.2671, 19.8335, true),
    ('Ниш', 43.3209, 21.8958, false),
    ('Крагуевац', 44.0128, 20.9114, false),
    ('Суботица', 46.1008, 19.6650, false),
    ('Кралево', 43.7257, 20.6896, false),
    ('Чачак', 43.8914, 20.3497, false),
    ('Зренянин', 45.3836, 20.3907, false);
