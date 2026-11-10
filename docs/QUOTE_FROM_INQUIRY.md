# Creating a quote from a customer inquiry

The **Quotes** editor now uses a single editable path. The seller does **not** have to choose between a manual catalog, Shopify and custom wheel as three separate workflows.

## Default — use the customer's request

Open **Inquiries → [saved inquiry] → Create quote**. RimPilot carries over:

- linked customer (name and contact from the Customer record);
- linked inquiry and vehicle year, make, model, trim/version;
- customer-provided preferred wheel design, quantity, diameter, width, bolt pattern, offset and finish;
- nothing is invented when the customer did not supply a value: the **wheel quantity is left blank** and the seller must enter it before saving;
- sale prices, supplier costs and shipping start as editable **unconfirmed values**.

The seller can edit all quote fields, add other wheel items and enter the correct per-wheel or set-of-four prices. These quote values do **not** alter the underlying customer inquiry or the imported Shopify product.

## Optional: select a wheel from the store

Click **Select wheel from catalog** above the quote, or **Select from catalog** on an individual item. The importer lists **active Shopify models** stored through the CSV importer.

Selecting one of these wheels overlays the chosen item with the actual **public model name, product reference, storefront image, public description, and link**; variant labels from the Shopify export are shown **for seller verification only**. The customer's provided diameter, width, bolt pattern, offset, finish, quantity, and any manually entered quote prices are **preserved**.

The Shopify listing price is **not** copied to the quote. The shop may list a price for a different variant, custom configuration, a single wheel or a set. The seller must verify measurements, fitment and price.

## Optional: add a reference image without selecting a product

Each item has **Reference photo (optional)**. Upload JPG, PNG or WebP, maximum **8 MB**. The browser converts the uploaded reference into a smaller JPEG (generally under ~230 KB in encoded form) and stores it with the quote in the localhost workspace snapshot. The image appears in the seller view and the customer print/Save as PDF view.

If you upload your own image after choosing a storefront model, the local image replaces the quote's visual reference and its original product page link is cleared (the public model text remains editable). **The photo is not sent to OpenAI and is not automatically compared with the Shopify image catalog.**

**Privacy/scale limits:** Embedded photos increase PostgreSQL JSONB snapshot size. The single-workspace endpoint has a **2 MB** payload limit, so use modest photo counts and avoid real private customer data in demo records. The client receives any photo included in a printed quotation.

## Customer quotation

The browser's **Customer preview → Print / Save PDF** includes wheel photos, public description, edited specifications, finish, quantity and reviewed prices. **Internal costs, margins and supplier names must remain excluded.** It remains a browser print workflow, not a server-side PDF generator.

## Manual verification

1. Inquiries → Create quote from a saved inquiry with vehicle, model, finish and quantity. Verify those values are already in the draft.
2. Create from an incomplete inquiry. Verify quantity is blank and must be filled before saving.
3. Select a Shopify model and verify the photo/description are displayed and the customer's technical requirements and edited pricing remain unchanged.
4. Try a non-Shopify custom design with an uploaded photo and manual specs, confirm customer preview and print.
5. Refresh the browser and confirm the saved quotation is restored from the local workspace database.
6. Confirm the quote can be changed before order creation, but cannot be modified after an approved quote has been converted into an Order.

Current implementation is a local-only prototype and still requires Safari/browser testing before release.
