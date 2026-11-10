# RimPilot — AI inquiry analysis (local development)

The polished `src/main/resources/static/index.html` prototype now uses the localhost PostgreSQL workspace snapshot API (V11) for customer/inquiry/quote/order records, retaining browser `localStorage` as a fallback. The **Analyze message with AI** action alone calls the real **Java backend**, which forwards the text to the OpenAI API and returns structured fields for seller review.

## Requirements

- Java 21, Maven wrapper, running PostgreSQL for the existing Spring Boot app
- An OpenAI API account with usable API credits and a secret API key
- Run the prototype through the Spring Boot server, **not** as a `file://` page.

## Starting locally (macOS, zsh)

In the same terminal used to start Spring Boot:

```bash
export DB_USERNAME="$(whoami)"
export DB_PASSWORD=""
read -s "OPENAI_API_KEY?OpenAI secret key: "; echo
export OPENAI_API_KEY
./mvnw spring-boot:run
```

Open **http://localhost:8080/index.html**. Create an inquiry, paste a customer message, and click **Analyze message with AI**. Review and edit the filled fields and the proposed English reply before saving.

Never put the API key in HTML, JavaScript, `application.properties`, a screenshot, or Git. A key pasted into a terminal is sensitive; use the `read -s` approach above. The key remains only in the server's environment.

If port 8080 is in use, stop the other Spring Boot instance or start with:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

Open **http://localhost:8081/index.html** when running on 8081.

## Design and safety notes

- Endpoint: `POST /api/ai/analyze`, body `{"message":"..."}`.
- Uses OpenAI Chat Completions with strict JSON schema (model can be changed using `OPENAI_MODEL`; default `gpt-4o-mini`).
- Unknown facts remain `null`; required customer follow-ups and reply are suggested but **never sent**.
- Does not calculate a selling price, verify fitment, check supplier inventory, or save an inquiry into PostgreSQL.
- Seller-entered values are not overwritten by extracted values.
- The customer message is sent from the local server to OpenAI; test with fictitious content until privacy and retention requirements are addressed.
- The modern workspace now synchronizes its customer, inquiry, quote and order collections through the local-only `GET/PUT /api/workspace` PostgreSQL snapshot API. This is not normalized multi-user database CRUD.
- To confirm the server is actually running, check the terminal for `Tomcat started on port 8080`. A local HTML file cannot use the AI endpoint.
