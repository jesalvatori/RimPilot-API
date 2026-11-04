# RimPilot — portfolio demonstration (local only)

## Start

1. Make sure Docker Desktop and n8n are running.
2. Open the `feature/portfolio-demo-mvp` branch in VS Code.
3. Start PostgreSQL, configure `DB_USERNAME` / `DB_PASSWORD`, and run `./mvnw test`.
4. Run `./mvnw spring-boot:run`. If port 8080 is occupied, identify the existing process first.
5. Open **http://localhost:8080/demo.html** for the seller dashboard.
6. In n8n at **http://localhost:5678**, import `automation/rimpilot-demo-mock.json` for a no-credit test.
7. To test OpenAI, import `automation/rimpilot-demo-openai.json` and select your **existing** saved Header Auth credential in the OpenAI HTTP node. Do not add the key to exported JSON.

## Demo storyline

- **Incomplete message** in dashboard → `NEEDS_INFORMATION` → editable suggested English response.
- **Complete message** → `CATALOG_REVIEW` → inspect exact supplier configurations; empty matches trigger supplier consultation instead of invented availability.
- Seller enters an **explicitly fictitious, manually reviewed** draft amount and status.
- Print draft using browser **Print → Save as PDF**. It is *not* a server-generated PDF or a live commercial quote.
- Update status through `DRAFT`, `SENT`, `ACCEPTED`, `REJECTED` **manually**. These statuses don't send messages or assert a real customer response.

## Limitations

- The local web demo is lightweight **HTML/JavaScript**, not React.
- No automatic purchase-order, inventory, production, shipment, payment, or customer-facing approval.
- No pricing algorithm that reliably accounts for a specific configuration, shipping, taxes, margin, labor or fitment. Prices in the dashboard are manually reviewed, fictitious examples.
- No email/Instagram/Shopify production connectors.
- The service has no authentication, public-network hardening or data retention controls: **local demo only**. Do not publish a hosted instance as-is.
- No confirmed business time savings yet. Measure actual elapsed and active time in controlled comparable tests rather than inventing metrics.
- n8n import does not copy OpenAI credentials; the running Java server must be accessible from Docker via `host.docker.internal`.
- The OpenAI workflow makes a paid API call each full run; use the mock workflow to test routing cheaply.
