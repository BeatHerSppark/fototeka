-- Initial catalog. Photos live in the frontend under /images/products/<ref>-<n>.jpg.

INSERT INTO catalog.categories (name, slug)
VALUES ('Digital cameras', 'digital-cameras'),
       ('Film cameras', 'film-cameras'),
       ('Camcorders', 'camcorders'),
       ('Film & accessories', 'film-accessories');

CREATE TEMP TABLE seed_device
(
    ref INT, category VARCHAR, brand VARCHAR, model VARCHAR, grade VARCHAR, price NUMERIC, sale_price NUMERIC,
    description TEXT, damage_notes TEXT
) ON COMMIT DROP;

INSERT INTO seed_device
VALUES
(681, 'digital-cameras', 'Sony', 'Cyber-shot DSC-H300', 'VERY_GOOD', 12500, NULL, 'A 2014 bridge camera with a 20.1 MP sensor, 35x optical zoom and a 3" display. Easy to use and sharp even in lower light with the built-in flash. Comes with 4 rechargeable AA batteries, a charger and a 32 GB SD card.', 'One very light scratch on the lens, visible in the photos.'),
(675, 'digital-cameras', 'Olympus', 'E-420', 'VERY_GOOD', 16000, 14500, 'A compact 2008 DSLR with a 10 MP sensor and a Four Thirds mount. A good first interchangeable-lens camera. Comes with the 25 mm f/2.8 Zuiko Digital lens, a BLS-1 battery, charger, 2 GB CF card, strap and bag.', NULL),
(674, 'digital-cameras', 'Panasonic', 'Lumix DMC-G6', 'VERY_GOOD', 20000, NULL, 'A 2013 mirrorless camera with a 16.1 MP sensor and a 3" rotating display, for anyone who wants to get into photography. Comes with the 14-42 mm f/3.5-5.6 lens, battery, charger, 32 GB SD card, strap and bag.', NULL),
(650, 'digital-cameras', 'Canon', 'IXUS 190', 'VERY_GOOD', 9000, NULL, 'A pocket camera from 2017 with a 20 MP sensor, 10x optical zoom and a 2.7" display. Comes with an NB-11L battery, original charger, 8 GB SD card, case and strap.', 'A few tiny dust specks in the lens that do not show in photos.'),
(670, 'digital-cameras', 'Casio', 'Exilim EX-Z700', 'GOOD', 5500, NULL, 'A slim metal compact from 2006 with a 7.2 MP sensor and 3x optical zoom. Classic early-2000s colours. Comes with an NP-40 battery, original dock, 4 GB SD card and strap.', 'Dust in the lens that is visible in some photos.'),
(616, 'digital-cameras', 'Canon', 'PowerShot SD940 IS', 'DAMAGED', 5000, 4200, 'A tiny metal compact from 2009 with a 12.1 MP sensor, 4x optical zoom and a 2.7" display. Comes with an NB-4L battery, original charger, 8 GB SD card and strap.', 'Small crack on the body, light scratches on the lens and dust that appears as pale dots in photos.'),
(627, 'digital-cameras', 'Olympus', 'Mju 1040', 'GOOD', 5500, NULL, 'A metal compact from 2008 with a sliding cover, 10 MP sensor and 3x optical zoom. Comes with an LI-42B battery, charger, 8 GB card with adapter, case and strap.', NULL),
(667, 'digital-cameras', 'Nikon', 'Coolpix S60', 'VERY_GOOD', 7500, NULL, 'A 2008 compact with a large 3.5" touch display, 10 MP sensor and 5x optical zoom in a metal body. Comes with an EN-EL10 battery, original charger, 8 GB SD card and strap.', NULL),
(593, 'digital-cameras', 'Olympus', 'Tough TG-810', 'DAMAGED', 5000, NULL, 'A rugged 2011 camera, waterproof to 10 m, with a 14 MP sensor and 5x optical zoom. Made for holidays. Comes with an LI-50B battery, universal charger, 8 GB SD card and strap.', 'Small scratches on the lens, shown in the photos.'),
(521, 'film-cameras', 'Kiev', '4A', 'VERY_GOOD', 7000, NULL, 'A fully manual rangefinder from 1958 with the same design as the Contax II. 50 mm f/2 lens, self-timer and metal body. Comes with the original leather case and passport. For experienced photographers and brave beginners.', NULL),
(735, 'film-cameras', 'Praktica', 'Nova 1', 'GOOD', 3000, NULL, 'A fully manual SLR from 1965 with a classic design and a 50 mm f/2.8 lens. Over 60 years old and still takes excellent daylight photos. Comes with the original case.', 'Traces of moisture inside the lens.'),
(718, 'film-cameras', 'Belomo', 'Agat 18K', 'VERY_GOOD', 4500, NULL, 'A half-frame camera from 1988: 72 photos on a 36-exposure roll. Fully manual, with a 28 mm f/2.8 lens. Comes with a lens cap.', NULL),
(700, 'film-cameras', 'Olympus', 'AZ-300 Super Zoom', 'GOOD', 3000, 2600, 'An unusual-looking automatic camera from 1988 with a 38-105 mm zoom, autofocus and built-in flash. A great first film camera.', NULL),
(693, 'film-cameras', 'Zenit', 'E Olympic Edition', 'VERY_GOOD', 5000, NULL, 'The Moscow 1980 Olympic edition of the classic Zenit-E. Fully manual metal SLR with a 50 mm f/3.5 lens. Comes with the original leather case.', NULL),
(695, 'film-cameras', 'Canon', 'EOS 300V', 'VERY_GOOD', 7000, NULL, 'An automatic SLR from 2002 with full manual control when you want it. Autofocus and built-in flash. Comes with the 28-90 mm f/4-5.6 lens.', NULL),
(528, 'film-cameras', 'Konica', 'POP', 'VERY_GOOD', 6000, NULL, 'A bright red point and shoot from 1982 with a 36 mm f/4 lens and pop-up flash. Automatic exposure, manual film advance. Comes with a strap.', NULL),
(740, 'film-cameras', 'Fujifilm', 'Instax Mini 12', 'MINT', 7500, NULL, 'The most popular instant camera, fully automatic and simple to use. Comes in the original box with 2 AA batteries and a strap.', NULL),
(690, 'camcorders', 'Sony', 'DCR-PC8E', 'VERY_GOOD', 11000, NULL, 'A palm-sized MiniDV camcorder from 2001 with 10x optical zoom, a 2.5" rotating display and NightShot for filming in the dark. Comes with an NP-FM30 battery, original charger and a MiniDV tape.', NULL),
(692, 'camcorders', 'Rollei', 'Movieline SD 55', 'VERY_GOOD', 4500, NULL, 'A compact camcorder that records Full HD video straight to an SD card. 5x optical zoom, 3" rotating display and a built-in light. Comes with an NP-60 battery, charger and 8 GB SD card.', NULL),
(189, 'camcorders', 'Canon', 'Legria HF R206', 'VERY_GOOD', 10000, NULL, 'A 2011 Full HD camcorder with 20x optical zoom, a 3" rotating display and a low-light mode. Records to an SD card. Comes with a BP-110 battery, charger, 8 GB SD card and case.', NULL),
(165, 'camcorders', 'JVC', 'GR-DVL145EG', 'VERY_GOOD', 7000, NULL, 'A 2001 MiniDV camcorder with 16x optical zoom and a 2.5" display. That early-2000s home-video look. Comes with the original charger, battery and a MiniDV tape.', NULL),
(312, 'camcorders', 'Canon', 'MV530i', 'GOOD', 5500, NULL, 'A 2002 MiniDV camcorder with 18x optical zoom, a 2.5" rotating display and night mode. Comes with the original charger and battery.', NULL);

INSERT INTO catalog.articles (category_id, article_type, title, brand, model, description, condition_grade, damage_notes,
                              price, sale_price, quantity, status, seo_url, received_at, published_at, source_ref)
SELECT c.category_id, 'DEVICE', d.brand || ' ' || d.model, d.brand, d.brand || ' ' || d.model, d.description, d.grade,
       d.damage_notes, d.price, d.sale_price, 1, 'IN_STOCK',
       trim(BOTH '-' FROM lower(regexp_replace(d.brand || '-' || d.model, '[^a-zA-Z0-9]+', '-', 'g'))),
       now() - make_interval(days => 740 - d.ref, hours => 30),
       now() - make_interval(days => 740 - d.ref, hours => 30 - d.ref % 26),
       'aparateka:' || d.ref
FROM seed_device d
         JOIN catalog.categories c ON c.slug = d.category;

CREATE TEMP TABLE seed_accessory
(
    ref VARCHAR, brand VARCHAR, model VARCHAR, price NUMERIC, quantity INT, description TEXT
) ON COMMIT DROP;

INSERT INTO seed_accessory
VALUES
('147', 'Kodak', 'Gold 200 (35 mm, 36 exp.)', 800, 24, 'The best-known colour film. Warm tones, made for daylight and forgiving in the shade. ISO 200, 36 exposures.'),
('438', 'Kodak', 'ColorPlus 200 (35 mm, 36 exp.)', 760, 18, 'An affordable everyday colour film with a nostalgic look. ISO 200, 36 exposures.'),
('150', 'Kentmere', 'Pan 100 (35 mm, 36 exp.)', 450, 15, 'A black and white film for bright days, and a good one to learn on. ISO 100, 36 exposures.'),
('156', 'CineStill', '800T (35 mm, 36 exp.)', 1300, 8, 'Cinema film for the night: neon signs, street lights and red halos. ISO 800, 36 exposures.'),
('157', 'Kodak', 'Portra 400 (120)', 1200, 6, 'Professional medium-format film with soft pastel colours. ISO 400. Medium-format cameras only.'),
('439', 'Fujifilm', 'Instax Mini film (20 pack)', 1600, 20, 'Two packs of 10 instant photos for every Instax Mini camera. ISO 800.'),
('442', 'Duracell', 'Recharge AAA 750 mAh', 500, 12, 'Rechargeable NiMH batteries for flashes and small electronics.'),
('377', 'Metz', '28 CS-2 flash', 2500, 1, 'A folding external flash with several modes and wireless control. Works with 2 rechargeable AAA batteries.'),
('267', 'Helios', '44-2 58 mm f/2 (M42)', 5000, 2, 'The legendary lens with swirly bokeh. All-metal body and M42 mount.'),
('sd-card', 'Fototeka', 'SD card 32 GB', 600, 40, 'A tested SDHC memory card for cameras and camcorders.'),
('battery-nb4l', 'Fototeka', 'NB-4L battery', 900, 10, 'A spare rechargeable battery for Canon compacts that use NB-4L.'),
('battery-nb11l', 'Fototeka', 'NB-11L battery', 900, 10, 'A spare rechargeable battery for Canon compacts that use NB-11L.'),
('battery-cr123', 'Fototeka', 'CR123A battery (2 pack)', 450, 3, 'Lithium batteries for automatic film cameras.'),
('minidv', 'Fototeka', 'MiniDV tape 60 min', 350, 25, 'A blank tape for every MiniDV camcorder.'),
('pouch', 'Fototeka', 'Camera pouch', 700, 14, 'A padded pouch with a belt loop for compact cameras.');

INSERT INTO catalog.articles (category_id, article_type, title, brand, model, description, price, quantity, status,
                              seo_url, received_at, published_at, source_ref)
SELECT c.category_id, 'ACCESSORY', a.brand || ' ' || a.model, a.brand, a.brand || ' ' || a.model, a.description,
       a.price, a.quantity, 'IN_STOCK',
       trim(BOTH '-' FROM lower(regexp_replace(a.brand || '-' || a.model, '[^a-zA-Z0-9]+', '-', 'g'))),
       now() - INTERVAL '40 days', now() - INTERVAL '39 days 12 hours', 'aparateka:' || a.ref
FROM seed_accessory a
         JOIN catalog.categories c ON c.slug = 'film-accessories';

INSERT INTO catalog.article_images (article_id, url, sort_order)
SELECT a.article_id, '/images/products/' || split_part(a.source_ref, ':', 2) || '-' || n || '.jpg', n
FROM catalog.articles a
         CROSS JOIN generate_series(1, 2) AS n
WHERE split_part(a.source_ref, ':', 2) ~ '^\d+$';

INSERT INTO catalog.article_images (article_id, url, sort_order)
SELECT a.article_id, '/images/products/' || split_part(a.source_ref, ':', 2) || '.svg', 1
FROM catalog.articles a
WHERE split_part(a.source_ref, ':', 2) !~ '^\d+$';
