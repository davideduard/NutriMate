# NutriMate - Architectural Decisions

> Purpose: Document key architectural decisions, rationale, tradeoffs and future implications.

---

# AD-001: Backend as Source of Truth

## Decision

The Kotlin Backend will be the sole owner of:

- Users
- Restaurants
- Menu Items
- Nutrition Data
- Food Logs
- Recommendations
- Business Rules

The Chat Service (LLM) will NEVER access the database directly.

---

## Architecture

```text
               ┌─────────────┐
               │ PostgreSQL  │
               └──────┬──────┘
                      │
             owns all business data
                      │
               ┌──────▼──────┐
               │ Kotlin API  │
               │ Spring Boot │
               └──────┬──────┘
                      │ REST
          ┌───────────┴───────────┐
          │                       │
     Normal API             Chat Service
       Requests                 (LLM)
          │                       │
          └───────────┬───────────┘
                      │
                     User
```

---

## Rationale

- Single source of truth
- Business logic centralized
- Easier testing
- Easier migrations
- AI service becomes replaceable

---

## Consequences

The Chat Service:

❌ Cannot query Postgres

❌ Cannot execute SQL

❌ Cannot own business logic

It can only:

✅ Call tools

✅ Orchestrate prompts

✅ Generate natural language responses

---

Status: APPROVED

---

# AD-002: Tool Pattern for LLM Communication

## Decision

The Chat Service will expose tools to the LLM.

Those tools are wrappers around Backend REST APIs.

The LLM never receives database access.

---

## Flow

```text
User

↓

"I have 800 calories left"

↓

LLM understands intent

↓

Tool call:

search_menu(
 restaurant="KFC",
 maxCalories=800,
 minProtein=40
)

↓

Backend REST API

↓

Postgres Query

↓

Results

↓

LLM Response

↓

"Here are the best options..."
```

---

## Rationale

- Safe
- Type-safe
- Easy to extend
- Backend can evolve independently

---

Status: APPROVED

---

# AD-003: PostgreSQL as Primary Database

## Decision

NutriMate will use PostgreSQL as the primary database.

Nutrition values are nullable.

Missing values do not imply different schemas.

---

## Schema

### restaurants

```text
id UUID
name TEXT
website TEXT
nutrition_url TEXT
country TEXT

status
created_at
updated_at
```

---

### menu_items

```text
id UUID

restaurant_id UUID

name TEXT

description TEXT

calories NUMERIC NULL

protein NUMERIC NULL

carbs NUMERIC NULL

fat NUMERIC NULL

fiber NUMERIC NULL

sugar NUMERIC NULL

sodium NUMERIC NULL

source_type TEXT

confidence NUMERIC
```

---

## Relationship

```text
Restaurant

1

↓

N

Menu Items
```

Example:

McDonald's

- Big Mac
- McChicken
- McNuggets

KFC

- Twister
- Bucket
- Box Meal

---

## Why not Mongo

Mongo is flexible, but:

- nutrition queries are relational
- recommendations need filtering
- macro matching needs sorting

Examples:

```sql
protein > 40

calories < 700

ORDER BY protein DESC
```

Postgres is better suited.

---

Status: APPROVED

---

# AD-004: PDF Nutrition Extraction Pipeline

## Decision

Nutrition data is extracted by sending the PDF **directly to a vision-capable LLM**,
which reads the table from its real 2D layout and returns structured JSON:

PDF

↓

Vision LLM (native PDF input)

↓

Structured JSON

↓

Database

We previously reconstructed table columns from PDF token geometry and ran a two-pass
(detect-columns → extract) text prompt. That was abandoned: a flattened number stream
loses column alignment, and the irregular fibre column (2 cells vs 3 for other
nutrients) made the model miscount columns — pulling per-100g instead of per-serving
and scrambling protein. A vision model that *sees* the grid solves both for less code.

---

## Flow

```text
Restaurant file(s) — one or more PDFs/images

↓

LLMService.chatWithFiles  (base64 attachments, OpenRouter "native" PDF engine)
  prompt = SystemPromptsConstants.EXTRACT_MENU

↓

Vision LLM reads the layout directly

↓

[
 {"name":"Hamburger","basis":"per100g","servingGrams":105,"proteins":12.4,"fats":8.4, ...}
]

↓

Jackson → List<LLMMenuItem> → toMenuItem() → Postgres
```

## The LLM extracts, code computes

The single most important rule: **the LLM never does arithmetic.** It copies the printed
numbers and tags their basis; all computation happens in Kotlin (`toMenuItem`). LLMs are
unreliable multipliers, and asking one to convert per-100g → per-serving was a steady source
of wrong values.

So the extraction target is **per-100g values, exactly as printed**, plus:

- `servingGrams` — net portion weight (from the name / "cantitate netă").
- `basis` — `"per100g"` or `"perServing"`. Menus mix the two (mains per-100g, drinks/add-ons
  per-serving), sometimes within one row. `toMenuItem` rescales `perServing` items to per-100g
  (`value × 100 / grams`) so storage is uniform.

`kcal` is **not read off the menu** — it is computed from the macros (Atwater 4/4/9). This
kills the "energy column decoupled from the macros" failure mode entirely. Per-serving values
(`kcalPerServing`, etc.) are derived on demand as `per100g × servingGrams / 100`.

## Model requirement

The model MUST support native file/vision input. Tier matters on dense tables:

- `google/gemini-2.5-flash` — correct.
- `google/gemini-2.5-flash-lite` / `*-preview` — too weak (misread columns, wrong basis). Avoid.

## Limits — garbage in, garbage out

This pipeline is correct only when the **source** is self-consistent (McDonald's: clean per-100g
+ per-serving columns → exact results). Some sources are not: Calif's print-to-PDF uses an
obfuscated font (no text layer, vision-only) and prints contradictory bases — e.g. one drink's
energy is per-100ml while its carbs are per-bottle. No prompt or model fixes contradictory data.
The rule: ship what the source supports consistently; don't tune extraction against a broken source
(see AD-007 for branded drinks).

---

## Keep Original Source

Every imported file must be stored.

```text
restaurant_sources

id

restaurant_id

source_url

pdf_path

processed

processed_at
```

This allows:

- reprocessing
- improved extraction later
- auditing

---

Status: APPROVED

---

# AD-005: Restaurant Discovery Pipeline

## Decision

Restaurant discovery is separated from menu extraction.

---

## Pipeline

```text
Delivery Platform

↓

Restaurant Names

↓

restaurants table

status=DISCOVERED

↓

Manual Nutrition Source Search

↓

nutrition_url added

status=SOURCE_FOUND

↓

PDF Extraction

↓

status=PARSED

↓

Human Verification

↓

status=VERIFIED
```

---

## Restaurant States

```text
DISCOVERED

SOURCE_FOUND

PARSED

VERIFIED
```

---

## Rationale

Restaurant discovery and nutrition extraction evolve independently.

This enables:

- manual onboarding initially

- automated discovery later

- monitoring updates

---

Status: APPROVED

---

# AD-006: Chat Service Responsibilities

The Chat Service owns:

✅ OpenAI / Claude

✅ Tools

✅ Prompts

✅ Conversation History

✅ Embeddings (future)

✅ RAG (future)

---

The Chat Service DOES NOT own:

❌ Database

❌ SQL

❌ Business Rules

❌ User State

❌ Recommendation Logic

---

Status: APPROVED

---

# AD-007: Branded Drinks from a Product Database, Not Menus

## Decision

Branded packaged drinks (Coca-Cola, Sprite, Fanta, Monster, Fuze Tea, Dorna, etc.) are NOT
extracted from restaurant menus. They come from a canonical product source (a nutrition/product
database, or a small hardcoded SKU list) and are linked to restaurants, not re-parsed per venue.

Only **restaurant-made food** (the items unique to a venue) is extracted from that venue's menu.

## Rationale

A branded drink is the same product everywhere — a 330ml Coke is identical at Calif and McDonald's.
Re-OCRing it from each menu is wasted effort and actively harmful: menus print these inconsistently
(per-100ml vs per-bottle, sometimes contradictory within one row), so extraction yields worse data
than the manufacturer's known values. There are only a few dozen such SKUs; capture them once,
correctly.

## Consequences

- Drinks get exact, consistent nutrition regardless of which menu they appear on.
- Menu extraction is freed to focus on the food it's actually good at.
- A drink referenced by a menu but not yet in the product list is flagged for one-time onboarding,
  not parsed inline.

## Discovered from

The Calif menu: a self-consistent extraction was impossible because the source itself disagreed
on basis between drinks (see AD-004 "Limits"). Food extracted cleanly; drinks did not.

Status: APPROVED

---

# Future Considerations

- pgvector for semantic food search

- Recommendation engine

- User preference embeddings

- Menu image extraction

- Delivery platform integrations

- Background restaurant monitoring

- Product database for branded drinks/snacks (AD-007)

---

Last Updated: 2026-06-20