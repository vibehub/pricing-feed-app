# Pricing Feed App (Spring Boot + Angular + Postgres)

## Run (Docker)
```bash
docker compose up --build
```

- Frontend: http://localhost:4200
- Backend: http://localhost:8080

## CSV Upload
Headers: `Store ID, SKU, Product Name, Price, Date` (Date = `YYYY-MM-DD`)

Sample: `docs/sample_feed.csv`

## API
- POST `/api/prices/upload` (multipart `file`)
- GET `/api/prices` (filters + pageable)
- PUT `/api/prices/{id}`

## Notes
- Upload is an upsert based on `(storeId, sku, priceDate)`.
- Flyway manages schema.
- Optimistic locking via `rowVersion`.
"# pricing-feed-app" 
