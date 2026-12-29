-- Demo history (source = 'DEMO') so the reports and "bought together" have data: 41 orders over the last six months.
-- Every order is one sold camera; a growing share also has an accessory accepted as a recommendation.

DO
$$
    DECLARE
        per_month   INT[]  := ARRAY [3, 5, 6, 8, 9, 10];
        models      TEXT[] := ARRAY ['Canon IXUS 190', 'Olympus AZ-300 Super Zoom', 'Canon EOS 300V', 'Sony DCR-PC8E', 'Casio Exilim EX-Z700', 'Praktica Nova 1'];
        accessories TEXT[] := ARRAY ['pouch', '147', '438', 'minidv', 'sd-card', '150'];
        first_names TEXT[] := ARRAY ['Ana', 'Marko', 'Elena', 'Stefan', 'Ivana', 'Filip', 'Sara'];
        cities      TEXT[] := ARRAY ['Skopje', 'Bitola', 'Ohrid', 'Tetovo', 'Kumanovo'];
        month_start TIMESTAMPTZ;
        span        INTERVAL;
        placed      TIMESTAMPTZ;
        received    TIMESTAMPTZ;
        shipped     TIMESTAMPTZ;
        n           INT    := 1000;
        slot        INT;
        with_extra  BOOLEAN;
        sold        catalog.articles;
        template    catalog.articles;
        extra       catalog.articles;
        extra_price NUMERIC;
        items       NUMERIC;
        by_card     BOOLEAN;
        customer    TEXT;
    BEGIN
        FOR m IN 1..6
            LOOP
                month_start := date_trunc('month', now() AT TIME ZONE 'Europe/Skopje' - make_interval(months => 6 - m)) AT TIME ZONE 'Europe/Skopje';
                -- The current month only has room up to a few days ago.
                span := LEAST(INTERVAL '26 days', GREATEST(now() - INTERVAL '4 days' - month_start, INTERVAL '0'));
                FOR k IN 1..per_month[m]
                    LOOP
                        n := n + 1;
                        slot := n % 6 + 1;
                        placed := date_trunc('day', month_start + span * k / (per_month[m] + 1)) + make_interval(hours => 7 + n % 9);
                        -- Weekend orders move to the previous Friday to keep the demo simple.
                        placed := placed - make_interval(days => GREATEST(extract(ISODOW FROM placed)::INT - 5, 0));
                        shipped := placed + CASE WHEN n % 11 = 0 THEN INTERVAL '1 day' ELSE INTERVAL '2 hours' END;
                        received := placed - INTERVAL '9 days';
                        with_extra := n % 10 < m + 1;
                        by_card := n % 3 = 0;
                        customer := first_names[n % 7 + 1];

                        SELECT * INTO template FROM catalog.articles WHERE model = models[slot] AND status = 'IN_STOCK';
                        SELECT * INTO extra FROM catalog.articles WHERE source_ref = 'aparateka:' || accessories[slot];

                        INSERT INTO catalog.articles (category_id, article_type, title, brand, model, description,
                                                      condition_grade, price, quantity, status, seo_url, received_at, published_at, source_ref)
                        VALUES (template.category_id, 'DEVICE', template.title, template.brand, template.model, template.description,
                                'GOOD', template.price, 0, 'SOLD', template.seo_url || '-' || n, received,
                                received + make_interval(hours => CASE WHEN n % 12 = 0 THEN 40 ELSE 6 + n % 16 END), 'demo:' || n)
                        RETURNING * INTO sold;

                        extra_price := round(extra.price * 0.9);
                        items := sold.price + CASE WHEN with_extra THEN extra_price ELSE 0 END;

                        INSERT INTO sales.orders (order_id, customer_name, customer_email, status, items_total, shipping_cost, total, payment_method, source, created_at)
                        VALUES (n, customer || ' (demo)', 'demo' || n || '@example.com', 'DELIVERED', items, 150, items + 150,
                                CASE WHEN by_card THEN 'CARD' ELSE 'COD' END, 'DEMO', placed);
                        INSERT INTO sales.order_items (order_id, article_id, quantity, unit_price)
                        VALUES (n, sold.article_id, 1, sold.price);
                        IF with_extra THEN
                            INSERT INTO sales.order_items (order_id, article_id, quantity, unit_price, is_upsell)
                            VALUES (n, extra.article_id, 1, extra_price, TRUE);
                        END IF;
                        INSERT INTO payment.payments (order_id, amount, method, status, cpay_ref, paid_at)
                        VALUES (n, items + 150, CASE WHEN by_card THEN 'CARD' ELSE 'COD' END, 'PAID',
                                CASE WHEN by_card THEN 'DEMO-' || n END, CASE WHEN by_card THEN placed ELSE shipped + INTERVAL '3 days' END);
                        INSERT INTO shipping.shipments (order_id, courier, recipient_name, phone, address, city, postal_code, waybill_no, status, shipped_at, delivered_at)
                        VALUES (n, 'Demo courier', customer || ' (demo)', '070 000 000', 'Demo street ' || n, cities[n % 5 + 1], '1000',
                                'FT-' || lpad(n::TEXT, 7, '0'), 'DELIVERED', shipped, shipped + INTERVAL '3 days');
                    END LOOP;
            END LOOP;
    END
$$;

-- Matching display counters: roughly one in four displays was accepted.
UPDATE recommendation.recommendations r
SET add_count     = sales.adds,
    display_count = sales.adds * 4 + 3
FROM (SELECT device.model, extra.article_id, count(*) AS adds
      FROM sales.order_items extra
               JOIN sales.order_items main ON main.order_id = extra.order_id AND NOT main.is_upsell
               JOIN catalog.articles device ON device.article_id = main.article_id
      WHERE extra.is_upsell
      GROUP BY device.model, extra.article_id) AS sales
WHERE r.source_model = sales.model
  AND r.accessory_id = sales.article_id;

ALTER TABLE sales.orders ALTER COLUMN order_id RESTART WITH 1042;
