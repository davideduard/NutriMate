# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Response Style

Always start every response with the user's name: **Eduard**.

## Error Handling Pattern

All errors must flow through `AppException` → `GlobalExceptionHandler`. No other exception type should escape a controller or service.

- Wrap any infrastructure call (`save`, external HTTP, etc.) in `try { ... } catch (e: Exception)` and rethrow as `AppException(HttpStatus.INTERNAL_SERVER_ERROR, "...")` — every infra failure is a 500, no need to rethrow `AppException` separately
- Business-rule violations (e.g. duplicate email detected via a pre-check) throw `AppException` directly with the appropriate status
- Controllers and services never leak Spring/JPA/IO exceptions to the caller — the client only ever sees `AppException` responses
- `GlobalExceptionHandler` handles `AppException` by status; `handleGeneric` is the last-resort fallback for anything unexpected

## Commands

```bash
# Build
./gradlew build

# Run (requires Postgres running + OPEN_ROUTER_API_KEY in .env)
set -a; source .env; set +a; ./gradlew bootRun

# Run all tests
./gradlew test

# Run a single test
./gradlew test --tests "com.example.nutrimate.NutrimateApplicationTests.contextLoads"
```

## External Dependencies

The app requires before it will start:

- **PostgreSQL** at `localhost:5432`, database `NutriMate` (default user: `postgres`, password: `root`) — override via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` env vars
- **An LLM endpoint** — defaults to OpenRouter (`llm.base-url`, `llm.model`, `llm.api-key` in `application.properties`). PDF extraction needs a vision-capable model (`google/gemini-2.5-flash`); avoid `-lite`, it misreads dense tables. `OPEN_ROUTER_API_KEY` lives in `.env` (gitignored). A local Ollama endpoint works for text-only calls via the commented override.

Schema is managed by `spring.jpa.hibernate.ddl-auto=update` — Hibernate creates/alters tables on startup, no migration files needed.

## Architecture

NutriMate is a Kotlin/Spring Boot backend that serves as the sole source of truth for all data. The LLM is a stateless tool-caller — it never touches the database directly.

### PDF Menu Extraction Pipeline (current focus)

```
POST /api/menu/extract (restaurantName + one or more PDF/image files, all named `file`)
  → PDFProcessingService
    → LLMService.chatWithFiles(EXTRACT_MENU, attachments)
       → OpenRouter /chat/completions, each attachment sent as a base64 `file`
         (or `image_url`) content part; PDFs use the "native" engine
       → returns raw JSON string
    → extractJsonArray() strips any stray markdown fences
    → Jackson deserializes to List<LLMMenuItem>
    → upserts Restaurant (findByName or create)
    → toMenuItem() normalizes to per-100g + computes kcal, saves List<MenuItem>
  → returns MenuExtractionDTO
```

A vision model reads the file's real 2D layout in one call — no text extraction or column-detection pass. The earlier geometry-based `PdfTextExtractor` and two-pass prompts were removed (see AD-004).

**The LLM extracts, code computes** (AD-004). `EXTRACT_MENU` makes the model copy printed numbers only — never do arithmetic. It returns **per-100g** values plus `servingGrams` and a `basis` (`per100g`/`perServing`). `toMenuItem` rescales `perServing` items to per-100g, and computes `kcal` from the macros (Atwater 4/4/9) rather than trusting a printed energy cell. Per-serving values are derived as `per100g × servingGrams / 100`.

`LLMMenuItem` is the LLM deserialization target (data class, `@JsonIgnoreProperties(ignoreUnknown=true)`). `MenuItem` is the JPA entity. Kept separate so LLM schema changes don't cascade to the DB model.

Branded drinks are intentionally *not* trusted from menus — see AD-007.

### Data Model

`Restaurant` (1) → (N) `MenuItem`. Nutrient fields are nullable **`Double?`, per 100g**; plus `servingGrams: Int?`, a computed `kcal: Int?` (per 100g), and a transient `kcalPerServing`.

Restaurant states (from `ARCHITECTURAL_DECISIONS.md`): `DISCOVERED → SOURCE_FOUND → PARSED → VERIFIED` — the `status` field is planned but not yet in the entity.

### Restaurant Discovery (Python scripts at repo root)

- `retrieve_restaurants_from_bolt_food.py` — scrapes restaurant names from Bolt Food
- `load_restaurants.py` — bulk-inserts into the DB from `restaurants_data.json`

These are standalone data-seeding scripts, not part of the Spring app.

### LLMService

Calls any OpenAI-compatible `/chat/completions` endpoint (defaults to OpenRouter). Two methods: `chat(prompt)` for plain text, and `chatWithFile(prompt, bytes, filename, mimeType)` which routes by MIME type — images go in an `image_url` block, PDFs/docs in a `file` block with OpenRouter's `native` PDF engine. Only PDFs and images are provider-supported; convert other formats (Word, etc.) to PDF first. 15s connect / 3min read timeouts; sends a `Bearer` auth header when `llm.api-key` is set.

### Planned but not yet implemented

- Chat service with tool-calling pattern (LLM calls backend REST APIs as tools)
- User profiles, food logging, meal recommendations
- `restaurant_sources` table for tracking original PDFs and reprocessing
- pgvector for semantic search
