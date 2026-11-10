# Importing a Shopify wheel catalog into RimPilot

This integration is **manual CSV import**, not an ongoing Shopify API synchronization.

## Setup

1. Check out the `feature/shopify-catalog-import` branch.
2. Start PostgreSQL, set the same DB environment variables used by RimPilot, and launch `./mvnw spring-boot:run`.
3. Open `http://localhost:8080/index.html#catalog`.
4. Click **Import Shopify CSV** and choose a Shopify **Products** CSV export. Enter the store's **public HTTPS homepage URL** (not an admin URL), and select the store currency only if confirmed.
5. Submit. The browser uploads the file to your **local** Spring Boot process; Flyway V10 creates the product catalog table. The catalog shows imported items with Shopify-hosted images and storefront links.

### Example

- URL: `https://your-wheel-store.example`
- File: `products_export.csv` (exported from Shopify Products)
- Currency: select only after checking store settings; Shopify's Products CSV does not include a reliable currency column.

## Endpoints

- `POST /api/catalog/shopify/import` — multipart file field `file`, form fields `storeUrl` and optional `currency`. Bulk writes are restricted to localhost.
- `GET /api/catalog/shopify` — persisted public product listing.

The importer groups image and variant rows by **Handle**, creates or updates each product in PostgreSQL and skips non-wheel tools. Re-importing the same file updates existing handles instead of duplicating them. An import response reports created, updated and skipped products and up to 25 price-review warnings.

## Important boundaries

- **Do not commit real store CSV exports, private supplier tables, proprietary costs or API credentials to public GitHub**. Upload the CSV locally from the browser.
- Imported listed prices **are not automatically mapped to per-wheel or set-of-four selling prices**. The import records them separately with a review note. Variants and image URLs are retained as JSON fields for later review.
- Export prices might be zero, anomalous or a total for a whole set. The importer does not invent dimensions, fitment, supplier costs or margins.
- The visible **Manual / sample products** section now synchronizes manual/sample catalog data in the **V11 workspace snapshot** with localStorage as a fallback. Imported Shopify products are stored separately in **PostgreSQL V10**, not in browser storage.
- The **copy customer-facing link** button allows the seller to share a model with the customer before a quote. The AI recommendation engine does **not** yet automatically match requests against these imported models.
- Keep the backend bound to localhost for this prototype. Before deployment, add authentication/authorization to the import endpoint and broader API.
- The storefront pictures are loaded from Shopify's public CDN. They require an internet connection.
- This commit does not seed the database automatically; each developer imports their own CSV.
