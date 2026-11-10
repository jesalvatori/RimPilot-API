# RimPilot

**AI-assisted custom wheel sales workspace**  
Java 21 · Spring Boot 4 · PostgreSQL · Flyway · OpenAI API · JavaScript · Shopify CSV import

> **Portfolio project — local prototype.** RimPilot explores a real sales-workflow problem in the custom automotive wheel industry. The demonstration uses fictional records and does not disclose a partner company's internal financials, customer database, or credentials. Imported storefront data is supplied separately by the developer and is **not committed to this repository**.

## What problem does it solve?

Customers ask about custom wheels by message, often without supplying the vehicle, diameter, finish, quantity or destination. The seller must clarify the request, compare designs, check commercial details and present a quote — frequently across disconnected tools.

**RimPilot's goal:** organize the journey from an incoming inquiry to a reviewed quotation and the customer's decision, keeping the seller responsible for technical compatibility, prices and communications.

```mermaid
flowchart LR
    A[Customer message] --> B[Create inquiry]
    B --> C[AI extracts known details]
    C --> D[Seller reviews missing fields and reply]
    D --> E[Browse imported wheel catalog]
    E --> F[Select models for customer]
    F --> G[Review quote and prices]
    G --> H[Print / Save as PDF]
    H --> I[Record decision manually]
```

The diagram illustrates the **intended seller workflow**. The catalog selection, inquiry records and quote editing are currently separate operations; they are **not yet one automated end-to-end process**.

## Features in the current development branch

| Area | What's implemented | Important boundary |
| --- | --- | --- |
| **Overview** | Dashboard with inquiry and quote counts, recent inquiries and items requiring attention | Uses the modern PostgreSQL workspace bridge; browser copy remains as an offline fallback |
| **Inquiries** | Customer contact details, original message, status, missing fields, AI-generated reply draft; click a row to open details and edit | Saved through the PostgreSQL workspace snapshot API on localhost; browser cache is retained |
| **Real AI analysis** | `POST /api/ai/analyze` extracts vehicle and wheel requirements, flags missing details and suggests an English reply | OpenAI API key and credits required; no automatic messages or invented facts |
| **Customers** | Contact records, country/dialing-code selection, customer matching by name/email during intake, linked history, archive/edit, clickable rows | Saved through the PostgreSQL workspace snapshot API on localhost |
| **Quotes** | Editable quote prefilled from customer Inquiry; optional Shopify wheel selection with public photo/description/link; optional custom reference photo; editable quantities, specifications, finish, unit/set prices, shipping, notes and browser PDF preview | Shopify listed prices are **not** used automatically; fitment and quote price require seller review; modern quotes persist through the local PostgreSQL workspace snapshot |
| **Orders** | After quote approval: create one order, track separate payment/production/delivery statuses, supplier, carrier and tracking, activity history and completion after payment and receipt | Persisted as part of the unified workspace snapshot on PostgreSQL while running locally; no automatic payment or shipment integration |
| **Catalog — sample** | Manual products, sample pricing, searchable cards and product detail/edit view | Manual/sample records are part of the workspace snapshot; distinct from imported Shopify metadata |
| **Catalog — Shopify** | Import official **Shopify Products CSV**, consolidate rows by handle, store names/descriptions/images/variants/links and show real wheel photos | Imported metadata persists in PostgreSQL; **manual import, not live Shopify sync** |
| **Multi-wheel selection** | Select up to **12 active imported products**, review/remove choices, preview a public-facing presentation and copy one link | A customer-accessible link requires deployment of the standalone public HTTPS selection page |
| **Separate API workspace** | Legacy `demo.html` accesses various Java REST endpoints, persisted leads, matching configurations and reviewed quote operations | Older UI; not the same data store as the polished `index.html` |

**UI:** English-language responsive workspace with Overview, Inquiries, Quotes, Orders, Customers and Catalog, light/dark appearance, search and filters. Inquiries, Customers, Quotes and Catalog cards/rows can be opened by clicking them; edit controls are in their detail views.

### Architecture and data ownership

The workspace now has **two PostgreSQL-backed data stores** and a browser cache. They must not be confused:

| Component | Data source |
| --- | --- |
| `/index.html`: customers, inquiries, quotes, orders, manually entered catalog items | Local Java REST endpoint → PostgreSQL `workspace_snapshots` (V11) with browser `localStorage` as fallback |
| `/index.html`: **Analyze message with AI** | Real Java endpoint → OpenAI API |
| `/index.html`: **Imported storefront wheel catalog** | Java API → PostgreSQL |
| `/demo.html`: supported legacy lead/configuration/quote workflows | Java API → PostgreSQL |
| `/wheel-selection.html`: customer selection presentation | Read-only public metadata encoded in the URL fragment; no database access |

The interface is built with **HTML5, CSS, JavaScript, Tailwind CSS via CDN and Lucide icons**. A React frontend, normalized relational CRUD for the modern workspace and production authentication are **not implemented**. The current integration is a single-user versioned JSONB snapshot in PostgreSQL, not fully normalized tables.

## Run locally

**Requirements:** Java 21, PostgreSQL, Maven Wrapper (included), an optional OpenAI API key for real AI analysis, and an internet connection for CDN assets.

The datasource is currently configured for a database named `quoteflow` on `localhost:5432`; it retains the original database name for migration compatibility.

```bash
# From the project root
pg_isready -h localhost -p 5432

# Example for a local PostgreSQL setup using the current macOS user.
# Change these if your actual database credentials differ.
export DB_USERNAME="$(whoami)"
export DB_PASSWORD=""

./mvnw spring-boot:run
```

When startup is successful, open:

- **Main workspace:** http://localhost:8080/index.html
- **Imported catalog:** http://localhost:8080/index.html#catalog
- **Legacy API workspace:** http://localhost:8080/demo.html

If the console shows `BUILD FAILURE` or a PostgreSQL connection error, correct the server/credentials first. Look for the **first** `Caused by:` message above the final Maven stack trace. An application that has not started cannot serve the catalog or AI endpoints.

### Enable real AI analysis

Before starting Spring Boot, configure your secret key in the **same terminal**:

```bash
read -s "OPENAI_API_KEY?OpenAI secret key: "; echo
export OPENAI_API_KEY
./mvnw spring-boot:run
```

Open **New inquiry**, enter the customer's name and original message, and click **Analyze message with AI**. Review the detected information and proposed reply before saving or sending anything.

- ChatGPT subscriptions **do not include OpenAI API credits**.
- Never place API keys in code, client-side HTML, screenshots or Git.
- Test using fictional messages; a submitted customer message is sent to the OpenAI API.
- Details: [AI inquiry setup](docs/AI_INQUIRY_SETUP.md).

## PostgreSQL workspace persistence (local MVP)

Flyway migration **V11** adds `workspace_snapshots`. The main UI uses:

- `GET /api/workspace` to load the saved workspace (HTTP 204 when empty);
- `PUT /api/workspace` to save customers, inquiries, quotes, orders and manual catalog data as a single JSONB snapshot, using an `expectedVersion` concurrency check.

The first run migrates the current browser's `localStorage` workspace into this table when no database snapshot exists. After that, the database becomes the primary data source; browser storage is a local fallback. The endpoint is restricted to localhost and is **not a multi-user/production design**. Existing legacy `/api/quotes` endpoints remain separate and are not automatically synchronized with the modern workspace.

Opening RimPilot in multiple tabs and editing concurrently can cause a version conflict; the browser warns rather than silently overwriting data. Reload before further editing. Always take a database backup before major development changes.

See [MVP integration and verification](docs/MVP_COMPLETION_CHECKLIST.md).

## Catalog candidate suggestions

In **Inquiries**, open a saved customer request and click **Find catalog options**. The system loads actual imported Shopify catalog models and ranks candidates by explicit model, finish and diameter keywords. These are **deterministic keyword matches**, not AI-guaranteed technical compatibility. The seller reviews the models and may select them for a separate customer-facing wheel selection. AI extraction remains available in **New inquiry**.

## Import a Shopify wheel catalog

This feature imports a **Shopify Products CSV export**. It does **not** connect directly to a Shopify store or continually synchronize stock and prices.

1. Start the Java application with PostgreSQL running.
2. Open **Catalog → Import Shopify CSV**.
3. Select the **original Shopify Products CSV** (for example `products_export.csv`), not a separately reformatted review/analysis CSV.
4. Enter the storefront's **public HTTPS homepage URL**. Choose the store currency only when verified.
5. Submit. The API stores/updates products in PostgreSQL, and the imported models appear with photos and original public product links.

Importing the same export again **updates existing handles rather than duplicating products**. The API consolidates image and variant rows. An import summary includes inserted/updated/skipped counts and warnings for pricing that needs verification.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/catalog/shopify` | List imported public catalog products |
| `POST` | `/api/catalog/shopify/import` | Upload a Shopify CSV, restricted to requests from localhost |
| `POST` | `/api/ai/analyze` | Analyze the customer's original inquiry with real AI |

**Pricing safeguard:** storefront prices may refer to variants or sets, be zero or require verification. They are stored as **reference data**, **never automatically treated as verified per-wheel/set-of-four prices**. Supplier acquisition costs, margins, fitment, offsets, availability and lead times cannot be inferred from this CSV. Quote pricing remains a separate seller-reviewed workflow.

The imported public catalog is stored in `shopify_catalog_products` (Flyway migration **V10**), while the modern workspace snapshot uses **V11**; earlier migrations **V1–V9** define the initial products, supplier, lead, wheel configuration and quote backend structures.

See [Shopify CSV import guide](docs/SHOPIFY_CSV_IMPORT.md).

## Share multiple wheel designs with one link

The imported catalog supports sharing a curated selection of **up to 12 active wheels**.

1. In **Catalog → Imported storefront models**, check **Select** on the desired cards.
2. Click **Selected wheels (N)** to review and remove choices.
3. Click **Preview** to open the customer-facing layout: one page with photos, product names and links to the original storefront listings.
4. To share it with someone **outside your computer**, publish `src/main/resources/static/wheel-selection.html` on a public HTTPS website.
5. Enter that page's HTTPS URL in **Public selection page URL**, then select **Copy single link** and send it manually to the customer.

> **A `localhost` link cannot be opened by customers.** The selection interface is implemented, but **hosting/deployment is a separate step and has not been completed here**.

The URL fragment contains **public product names, image URLs and product links**, not customer details, supplier costs, hidden margins or internal quotes. The selection page is a read-only presentation, **not** an order, payment, formal quote, automatic email or Shopify collection. Do not include confidential data in it; the URL contents are not encrypted.

See [multi-wheel sharing guide](docs/SHARE_WHEEL_SELECTION.md).

## Editable quote from an inquiry

The quotation begins with the customer's **existing Inquiry**. It carries the customer, vehicle and known wheel preferences into an editable wheel item. Unknown wheel details, including quantity, are left blank for the seller to complete.

There is just **one quote-editing workflow**: complete/edit the proposed wheel directly; optionally choose an existing model from **Select wheel from catalog** (adds its public image, name, description and link without discarding customer specifications or prices), or attach an **optional reference photograph** to a wheel that is not in the store. Both the seller preview and the customer quotation can show the image. Price fields always require commercial review.

Details: [Quote from inquiry guide](docs/QUOTE_FROM_INQUIRY.md).

## Quoting and safeguards

- Unit + set-of-four pricing: five wheels can be represented as one set of four plus one individual wheel when commercial prices are configured.
- Supports seller-reviewed draft/revision flows, validity, discount, freight and manually recorded statuses such as **Draft**, **Ready to send**, **Sent**, **Awaiting approval**, **Approved**, **Declined** and **Expired**.
- **Print / Save as PDF** uses the browser's printing feature; there is no server-side PDF generator.
- Supplier costs and margins should remain internal and are excluded from customer-facing printouts.
- The system **does not verify physical wheel fitment** or guarantee that a configured wheel is suitable for a given vehicle.
- No actual messages are sent when marking a quote as sent; those actions are recorded/simulated in the prototype.

## Orders — tracking after quote acceptance

Open an **Approved** quote and select **Create order**, or open **Orders → New order**. Each quote creates at most one linked order with a snapshot of the customer, approved total, currency and wheel items.

Orders have a progress timeline, independent **Payment / Production / Delivery** statuses, supplier, carrier, tracking number, internal notes and a timestamped change history. After the seller confirms **Paid** and **Delivered**, an order can be marked **Completed** and becomes read-only. The source quote is protected from editing or deletion after order creation.

The Orders feature uses the **PostgreSQL-backed workspace snapshot** when running on localhost, with localStorage fallback. It does not automatically collect payments, communicate with suppliers or verify tracking.

Details: [Orders tracking guide](docs/ORDERS_TRACKING.md).

## Existing automation research

The repository also contains **n8n workflow examples** for mocked intake and real OpenAI extraction. They are separate prototypes, not proof of a working inbound Instagram/WhatsApp/email integration.

| Workflow file | Purpose |
| --- | --- |
| `automation/rimpilot-demo-mock.json` | No-cost mock flow |
| `automation/rimpilot-demo-openai.json` | Real OpenAI-based intake demonstration |
| `automation/rimpilot-intake-starter.json` | Initial integration experiment |

See [demo runbook](docs/DEMO_RUNBOOK.md).

## Current limitations and next steps

**Not yet production-ready.** Priority work includes:

1. **Normalize and secure persistence:** replace the single-user JSONB workspace snapshot with relational customer/inquiry/quote/order tables and authenticated APIs before a multi-user deployment.
2. **Customer-facing sharing deployment:** host the read-only multi-wheel selection page on a public HTTPS address.
3. **Catalog matching:** keyword shortlist from a saved inquiry to real imported storefront products is implemented. More sophisticated AI ranking and verified vehicle fitment remain future work.
4. **Commercial pricing validation:** separately configure supplier quotes, unit/set pricing and freight rather than relying on storefront listed prices.
5. **Security:** authentication, role-based access, restricted imports, API rate limiting, input validation, privacy and logging before remote deployment.
6. **QA:** run Java tests, exercise Flyway migrations and end-to-end CSV upload, and test interactions on Safari/mobile plus printed proposals. Syntax checks alone do not establish runtime correctness.
7. **Optional Shopify Admin API sync** after authorization and security work; current implementation is manual CSV-based.

**Not within the current MVP:** inventory management, payment processing, automated manufacturing/shipping integrations, automatic messaging or guaranteed compatibility matching.

## Verification and project status

**Repository visibility:** This GitHub repository is currently private. To show the code to recruiters, invite the intended reviewers or prepare a separately reviewed public portfolio version. Do not make the repo public while it contains real business data or secrets.\n\nThis README documents features **present in the `feature/mvp-completion-integration` development branch and its ancestor feature branches**. It does **not** imply they have all been merged into `main` or tested end-to-end.

- Workspace JavaScript has passed syntax checks during development; some interactive changes still need live browser verification.
- The full Shopify import, Java backend and external sharing workflow require local smoke tests.
- Earlier tests/workflows in the repository cover parts of the app; they do not automatically validate every recently introduced feature.
- Suggested checks: `./mvnw test`, `node scripts/test-workspace.cjs` (Node.js if available), manual AI/CSV integration, print/PDF and keyboard navigation.

## Security and repository hygiene

This repository should contain **code, sample data and documentation**, not original store exports, private cost spreadsheets, actual customer records or API keys. The originating business is intentionally not named or linked in project-facing documentation.

## Technology stack

**Backend:** Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway, Maven, JUnit/Mockito, Apache Commons CSV.  
**AI/automation:** OpenAI API with server-side key, n8n demonstration workflows.  
**Frontend:** HTML, CSS, JavaScript, Tailwind CSS (CDN), Lucide icons.  
**Commerce data:** manual Shopify Products CSV import and public Shopify CDN image references.

## License

No license has been selected. Without an explicit license, code reuse rights are not automatically granted to third parties.
