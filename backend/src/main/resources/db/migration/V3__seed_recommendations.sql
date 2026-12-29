-- COMPATIBLE rules: camera model -> accessory. Score decides the order, at most 3 are shown.

INSERT INTO recommendation.recommendations (source_model, accessory_id, rec_type, score, discount_pct)
SELECT device.model, accessory.article_id, 'COMPATIBLE', rule.score, rule.discount_pct
FROM (VALUES ('digital-cameras', '%', 'sd-card', 90, 15),
             ('digital-cameras', '%', 'pouch', 70, 10),
             ('digital-cameras', 'Canon PowerShot SD940 IS', 'battery-nb4l', 95, 15),
             ('digital-cameras', 'Canon IXUS 190', 'battery-nb11l', 95, 15),
             ('film-cameras', '%', '147', 90, 10),
             ('film-cameras', '%', '150', 70, 10),
             ('film-cameras', '%', '156', 50, 5),
             ('film-cameras', 'Olympus AZ-300 Super Zoom', 'battery-cr123', 95, 15),
             ('film-cameras', 'Fujifilm Instax Mini 12', '439', 99, 10),
             ('camcorders', '%', 'minidv', 90, 15),
             ('camcorders', '%', 'sd-card', 90, 15),
             ('camcorders', '%', 'pouch', 60, 10)) AS rule (category, model, accessory_ref, score, discount_pct)
         JOIN catalog.categories c ON c.slug = rule.category
         JOIN catalog.articles device ON device.category_id = c.category_id AND device.model LIKE rule.model
         JOIN catalog.articles accessory ON accessory.source_ref = 'aparateka:' || rule.accessory_ref;

-- Category-wide rules that do not fit a specific model.
DELETE
FROM recommendation.recommendations r
    USING catalog.articles accessory
WHERE accessory.article_id = r.accessory_id
  AND ((r.source_model = 'Fujifilm Instax Mini 12' AND accessory.source_ref <> 'aparateka:439')
    OR (r.source_model = 'Olympus E-420' AND accessory.source_ref = 'aparateka:sd-card')
    OR (r.source_model IN ('Rollei Movieline SD 55', 'Canon Legria HF R206') AND accessory.source_ref = 'aparateka:minidv')
    OR (r.source_model IN ('Sony DCR-PC8E', 'JVC GR-DVL145EG', 'Canon MV530i') AND accessory.source_ref = 'aparateka:sd-card'));
