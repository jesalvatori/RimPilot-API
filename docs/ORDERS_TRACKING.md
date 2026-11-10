# Orders — post-approval fulfillment tracking

**Status:** Frontend MVP in `src/main/resources/static/orders.js`, linked to the existing `index.html` demo quotes. **Orders, Quotes and Customers now synchronize through the local-only PostgreSQL workspace snapshot (Flyway V11), with `localStorage` retained as a fallback copy.** This is a single-user JSONB workspace bridge, not normalized production Order tables. No actual payments, manufacturing requests or carrier updates are sent.

## Workflow

1. In **Quotes**, approve a seller-reviewed quote (or open an existing approved quote).
2. Choose **Create order** in its detail view, or open **Orders → New order** and select an approved quote.
3. Each quote can create **only one order**. The order preserves a snapshot of quote number, customer, total, currency, vehicle and line items.
4. Open **Orders** to search/filter orders and click a record to see its timeline and update it.
5. Set status manually in three independent dimensions:
   - **Payment:** Unpaid → Partially paid → Paid, or Refunded
   - **Production:** Not requested → Requested → In production → Finished
   - **Delivery:** Not shipped → Shipped → Delivered
6. Add supplier name, carrier name, tracking number and internal notes. Saving records changes in an append-only UI history with timestamps.
7. After **Paid** and **Delivered**, click **Mark completed** to close the order. Completed orders are read-only.

A supplier is required before requesting production; production must be finished before shipping; shipment must be registered before delivery. Statuses are editable manually and are not verified against a payment provider or a tracking API.

## Quote integrity and duplicates

A quote with an order cannot be deleted or edited in the modern workspace. It remains linked and preserves its approved commercial snapshot. Duplicate the quote for new commercial terms rather than modifying the original. A quote must have `Approved` status to create an order.

## What this does not do

- Does not collect or verify actual payment
- Does not automatically send purchase orders to suppliers
- Does not verify factory production, shipment, tracking or receipt
- Does not notify clients
- Does not yet use normalized Orders/Customers/Quotes tables: **the local single-user workspace JSONB snapshot now persists Orders in PostgreSQL**, alongside the other workspace collections. Multi-user REST entities should be added before production.

## Manual smoke test

1. In Orders, use **New order** and create an order from an approved demo quote.
2. Verify the new row, source quote, totals and that a second order cannot be created from the same quote.
3. Attempt to request production without Supplier — should be rejected.
4. Save Supplier and advance production stages.
5. Attempt to mark Delivered before Shipped — should be rejected.
6. Finish production, mark Shipped, then Delivered.
7. Mark payment Paid and complete the order; verify it is read-only.
8. Refresh the page and verify the order plus activity history remain.
9. Verify the original quote cannot be edited/deleted after order creation.
