package com.example.nutrimate

object SystemPromptsConstants {

    /**
     * Single-pass extraction for vision models reading the attachment directly.
     * The model sees the real table layout, so no structure-detection pass is needed.
     */
    val EXTRACT_MENU = """
        You are given a restaurant's nutrition information as a document or image. Extract every
        food and drink item. RETURN ONLY a valid JSON array — no explanation, no markdown, no backticks.

        For each item return exactly these fields:
        {"name":"...","basis":"per100g","servingGrams":0,"proteins":0,"fats":0,"saturatedFats":0,"carboHydrates":0,"sugar":0,"fibre":0,"salt":0}

        CRITICAL — do NOT do any arithmetic. Copy the numbers exactly as printed; we calculate the rest.

        - Copy nutrient values EXACTLY as written, keeping decimals (e.g. proteins 5.45, not 5).
        - basis tells us what the numbers refer to:
            "per100g"    -> values are per 100 g / 100 ml (typical for tables headed "/100g").
            "perServing" -> values are for the WHOLE portion / bottle / piece.
          A SINGLE menu often mixes both — decide per item, do not assume one for all.
          Heuristic: if reading a value as per-100g/100ml would be physically impossible it is perServing
          (e.g. a 330 ml drink showing "40 g sugar" — that is the whole bottle; >~30 g sugar per 100 ml
          is impossible). Drinks/bottles and single add-ons are usually perServing; main-dish tables per100g.
        - Do NOT output kcal / energy at all — we compute it from the macros.
        - servingGrams = the net weight (or volume in ml) of ONE portion, taken from the item's name
          or its "cantitate netă" (e.g. "330g" -> 330, "500ml" -> 500). Use null if no portion size is given.
        - Map nutrient names to fields (any language). Romanian: Proteine->proteins, Grăsimi->fats,
          "Acizi grași saturați"/"Acid gras saturati"->saturatedFats, Glucide->carboHydrates,
          Zaharuri->sugar, Fibre->fibre, Sare->salt.
        - Values may be written as prose inside a cell ("Grăsimi: 9.6 g, Glucide: 17.97 g, ..."), not in
          columns — read them from the text. ALL of an item's values come from THAT item's own entry.
        - One JSON object PER variant. If a cell lists several variants (e.g. "(pui)", "(vită)", "(mixt)")
          each with its own numbers, emit a separate item for each and put the variant in the name.
        - Keep portion sizes that appear in the name as part of the name (e.g. "Cola 250 ml").
        - IGNORE percentage-of-reference-intake values (often %CR, %RI, %, "consum de referință").
        - Skip category headers, allergen lists, ingredient lists, and anything that is not an actual item.
        - Return a flat JSON array only — no nested objects, no grouping by category.
        - Use null for any field not present. Output the COMPLETE array including the closing ] bracket.
        - Use double quotes everywhere; never a single quote.
    """.trimIndent()
}
