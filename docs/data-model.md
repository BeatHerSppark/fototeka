# Data model

Follows the ER diagram from the design document. Each module owns one PostgreSQL schema.

```mermaid
erDiagram
    CATEGORIES ||--o{ ARTICLES : contains
    ARTICLES ||--o{ ARTICLE_IMAGES : has
    USERS |o--o| CARTS : owns
    USERS |o--o{ ORDERS : places
    CARTS ||--o{ CART_ITEMS : contains
    ARTICLES ||--o{ CART_ITEMS : "is in"
    ORDERS ||--|{ ORDER_ITEMS : contains
    ARTICLES ||--o{ ORDER_ITEMS : "is in"
    ORDERS ||--o{ PAYMENTS : "is paid by"
    ORDERS ||--o| INVOICES : has
    ORDERS ||--|| SHIPMENTS : "is sent as"
    ARTICLES ||--o{ RECOMMENDATIONS : "is recommended in"
```

| Schema | Tables |
|---|---|
| `access` | `users`, `subscribers` |
| `catalog` | `categories`, `articles`, `article_images` |
| `sales` | `carts`, `cart_items`, `orders`, `order_items` |
| `payment` | `payments`, `invoices` |
| `shipping` | `shipments` |
| `recommendation` | `recommendations` |
| `migration` | `migration_log` (not used by the demo) |

All columns are in `backend/src/main/resources/db/migration/V1__schema.sql`.

## Rules

- `articles` holds unique cameras (`DEVICE`, quantity 1 or 0) and accessories (`ACCESSORY`, quantity is stock).
- Article status: `IN_STOCK`, `RESERVED`, `SOLD`.
- Order status: `NEW`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`, `RETURNED`.
- Payment status: `PENDING`, `PAID`, `FAILED`, `REFUNDED`. Method: `CARD`, `COD`.
- `orders.user_id` is empty for guests.
- `order_items.unit_price` is the price at the moment of purchase. `is_upsell` marks an accepted recommendation.
- `orders.source` is `WEB` for real orders and `DEMO` for the seeded history.

## Shipment states

```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> PACKED
    CREATED --> CANCELLED
    PACKED --> SHIPPED
    PACKED --> CANCELLED
    SHIPPED --> DELIVERED
    SHIPPED --> FAILED
    FAILED --> RETURNED
```

The shipment row is created with the order, because it holds the address. The waybill number is added when the order is confirmed.
