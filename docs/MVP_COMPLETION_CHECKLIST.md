# RimPilot — MVP integration, tests and release checklist

This document reflects the `feature/mvp-completion-integration` feature branch.

## Implemented in this branch

- [x] Main workspace has six tabs: Overview, Inquiries, Quotes, Orders, Customers and Catalog
- [x] Real server-side OpenAI extraction for inquiry message, with human review
- [x] Shopify Products CSV importer storing public storefront data in PostgreSQL (V10)
- [x] Customer-facing multi-model preview (up to 12 products), using only public product metadata
- [x] Orders with separately tracked payment, manufacturing, shipping and delivery, including manual event history and completed state
- [x] **Local PostgreSQL-backed workspace snapshot** for modern Customers, Inquiries, Quotes, Orders and manual catalog data (V11)
- [x] Conflict check on workspace writes, so concurrent updates cannot silently overwrite each other
- [x] In inquiry details, **Find catalog options** shows keyword-ranked candidates from actual imported storefront products
- [x] Node smoke tests for browser workspace and order state rules; GitHub Actions workflow to execute Node tests and Java/Maven tests with PostgreSQL
- [x] README and development documentation

## Required on developer Mac before declaring the release tested

- [ ] Check out the latest feature branch; have PostgreSQL running and `quoteflow` database accessible
- [ ] Run `./mvnw test` with `DB_USERNAME` and `DB_PASSWORD` set appropriately
- [ ] Run `node scripts/test-workspace.cjs` and `node scripts/test-orders.cjs`
- [ ] Start with `./mvnw spring-boot:run`, confirm Flyway V11 and successful boot
- [ ] Open `http://localhost:8080/index.html`, create a fictional customer/inquiry/quote/order, and refresh the browser; verify persistence
- [ ] In psql: `SELECT version, updated_at FROM workspace_snapshots;` (do not print customer data in public logs)
- [ ] Open two tabs and verify that editing in a stale tab returns a conflict warning rather than overwriting the newer version
- [ ] Import a Shopify Products CSV; verify no duplicates on reimport and review warning prices
- [ ] For an inquiry, check **Find catalog options** with a model/style keyword; verify unknown fitment is **not** represented as compatible
- [ ] Validate the quote workflow using quantities 1, 4 and 5 and confirm seller-only costs never appear in customer printouts
- [ ] Create Orders from approved Quotes, test duplicate prevention, missing supplier, production/shipment sequence, completion and refresh
- [ ] Test customer wheel selection preview, Safari/iPhone responsive layout, keyboard access, printable PDF and error states
- [ ] Verify no real customer PII, store CSV, API key or supplier cost sheet is committed to GitHub; the current repo is private, and publication would require separate review
- [ ] Check GitHub Actions configuration/billing: the new CI workflow currently reports `startup_failure` before jobs run; it has **not** validated Java/Node builds\n- [ ] Review PR and merge into `main` only after the above checks pass

## Not included in this local MVP

- Production authentication, permissions, multi-user accounts and audit logs
- Fully normalized REST CRUD for every modern workspace entity (V11 currently stores one JSONB snapshot for a single local workspace)
- Public hosting of the customer wheel-selection page (the page exists but deployment is external to this repo)
- Verified AI recommendation/vehicle fitment; candidate matching is deterministic keyword search
- Actual payment collection or payment-provider verification
- Shopify Admin API automatic synchronization (CSV import is manual)
- Supplier purchase-order submission, live carrier tracking, email/WhatsApp/Instagram integration
- Server-side PDF generator (Print / Save as PDF uses the browser)

## Useful commands

```bash
# Run in the project root:
git fetch origin
git switch --track origin/feature/mvp-completion-integration

pg_isready -h localhost -p 5432
export DB_USERNAME="$(whoami)"
export DB_PASSWORD=""

./mvnw test
node scripts/test-workspace.cjs
node scripts/test-orders.cjs
./mvnw spring-boot:run
```

**Important:** Do not paste terminal Git commands into `demo.html` or any source file. These commands belong in VS Code's Terminal. Save any unrelated local edits before switching branches.

## Data safety

The PostgreSQL integration is deliberately **localhost-only**. For the first run, when V11 has no workspace snapshot yet, the application can seed it from the existing local browser workspace. Subsequent loads use the PostgreSQL snapshot as source of truth. Browser localStorage is a fallback copy, not a separately merging database. **Back up the `quoteflow` database before large migrations** and avoid simultaneously editing in multiple tabs. Review any version-conflict notice.

This is a portfolio-quality **local MVP under final verification**, not a publicly deployed production service.
