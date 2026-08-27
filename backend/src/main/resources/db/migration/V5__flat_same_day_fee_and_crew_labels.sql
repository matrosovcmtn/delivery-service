-- Same-day urgency becomes a flat 500 RSD fee instead of a ×1.5 multiplier
-- (Danil, 2026-08-27): the multiplier scaled with every other surcharge, so a
-- heavy job with two loaders paid far more for urgency than the courier
-- actually charges.
update urgency_option
set multiplier = null,
    flat_surcharge_minor = 50000,
    currency = 'RSD'
where code = 'SAME_DAY';

-- Crew labels count loaders rather than describing roles — "водитель-грузчик"
-- read as a job title, not as a quantity.
update crew_option set label = '1 грузчик' where code = 'ONE';
update crew_option set label = '2 грузчика' where code = 'TWO';
