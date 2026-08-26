-- Belgrade same-city delivery is flat-priced: 3 900 RSD base, no per-km
-- component. Heavier loads pay the HEAVY surcharge on top (see below).
insert into route_tariff (origin_city_id, destination_city_id, base_fee_minor, per_km_rate_minor, currency)
select id, null, 390000, null, 'RSD'
from city
where name = 'Белград';

insert into load_size_option (code, label, surcharge_fee_minor, currency) values
    ('LIGHT', 'Мало вещей', 0, 'RSD'),
    ('HEAVY', 'Много вещей', 30000, 'RSD');

insert into urgency_option (code, label, multiplier, flat_surcharge_minor, currency) values
    ('STANDARD', 'Обычная · 1–2 дня', null, null, null),
    ('SAME_DAY', 'Срочная · сегодня', 1.5, null, null);

-- Placeholder rates: intercity and Novi Sad same-city pricing are not
-- confirmed yet, so the generic distance formula (700 RSD + 22 RSD/km over
-- road distance ≈ haversine × 1.3) keeps the calculator functional until the
-- real numbers arrive. The 3 900 RSD minimum order floor is real.
insert into pricing_config (id, road_distance_factor, generic_base_fee_minor, generic_per_km_rate_minor,
                            rounding_unit_minor, minimum_order_minor, currency)
values (1, 1.3, 70000, 2200, 5000, 390000, 'RSD');
