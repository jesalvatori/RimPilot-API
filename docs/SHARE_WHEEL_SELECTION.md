# Share a curated selection of wheel designs

RimPilot's **Catalog → Imported storefront models** offers multi-selection checkboxes for **active** Shopify products.

## Seller workflow

1. Open **Catalog** in the local RimPilot app after importing products.
2. Check **Select** on up to 12 imported storefront wheels (manual/demo products are excluded).
3. Click **Selected wheels (N)** to review the shortlist.
4. Click **Preview** to see the customer presentation in your own browser.
5. To produce a link a customer can open **outside your Mac**, publish `src/main/resources/static/wheel-selection.html` as a **public HTTPS static page**, e.g. `https://your-site.example/wheel-selection.html`.
6. Paste that full HTTPS URL into **Public selection page URL**, then click **Copy single link** and send it manually through your preferred messaging channel.

**Do not send a `localhost` URL to customers:** it refers to their own device, not your computer.

The public page does not require a running RimPilot backend or a database. All selected **public** product names, CDN image URLs, and original Shopify product URLs are embedded in the URL fragment. No supplier costs, quote prices, customer details or private business records are embedded. The fragment is not encrypted, so only public product data should be included.

The page displays photos and an **Open original product** link for each model, with a notice that fitment, customized configurations and commercial pricing require seller verification.

## Publishing with GitHub Pages (optional, once the feature is merged)

A standalone copy of the customer page is prepared at `docs/wheel-selection.html` for static hosting. **The current RimPilot-API repository is private.** Availability of GitHub Pages from private repositories depends on GitHub account/repository settings. A separate public static-only host is an alternative; do not publish the internal Java application or customer database.

1. Merge the tested feature branch into your GitHub repository's default branch. The Pages source can only publish files from the branch you select.
2. In the GitHub repository, open **Settings → Pages**.
3. Under **Build and deployment**, choose **Deploy from a branch**, your default branch and the **/docs** folder; save.
4. Open the published `wheel-selection.html` page using the Pages base URL GitHub displays. **Do not assume the URL works until Pages confirms deployment.**
5. Paste its full HTTPS address into RimPilot's **Public selection page URL** field before copying a selection link.

The published page is client-only and does not access the internal RimPilot API, database or OpenAI key. The URL fragment carries only intentionally selected public storefront metadata. GitHub Pages does **not** host the Java backend.

## Limits

- This is a **single read-only curated customer web page**, not a Shopify collection, not a quote and not an automatic message.
- The seller manually copies/sends the link. RimPilot cannot send messages on the seller's behalf.
- Selection is kept in the current browser tab until reloaded. A public page address, when supplied, is remembered in localStorage.
- Very long selections may exceed browser or messaging-service URL limits. Up to 12 models are supported.
- Existing product detail, import, quoting and internal cost functionality are unchanged.
- Full browser testing and static-page deployment must be completed before using a real public link.
