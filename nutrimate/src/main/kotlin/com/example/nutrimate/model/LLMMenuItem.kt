package com.example.nutrimate.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonValue
import kotlin.math.roundToInt

enum class NutrientBasis(@JsonValue val value: String) {
    PER_100G("per100g"),
    PER_SERVING("perServing")
}

/**
 * Values exactly as printed on the menu, plus their [basis] (per100g or perServing).
 * kcal is NOT extracted — we compute it. We normalise everything to per-100g in [toMenuItem].
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class LLMMenuItem(
    val name: String,
    val basis: NutrientBasis?,
    val servingGrams: Int?,
    val proteins: Double?,
    val fats: Double?,
    val saturatedFats: Double?,
    val carboHydrates: Double?,
    val sugar: Double?,
    val fibre: Double?,
    val salt: Double?
)

fun LLMMenuItem.toMenuItem(restaurant: Restaurant): MenuItem {
    val item = this
    val grams = item.servingGrams
    val factor = if (item.basis == NutrientBasis.PER_SERVING && grams != null && grams > 0) 100.0 / grams else 1.0
    fun per100(v: Double?): Double? = v?.let { (it * factor * 100).roundToInt() / 100.0 }

    val proteins = per100(item.proteins)
    val fats = per100(item.fats)
    val carbs = per100(item.carboHydrates)

    // ponytail: kcal via Atwater 4/4/9 (per 100g). Ignores alcohol (7 kcal/g) & fibre —
    // fine for food menus; add the 7*alcohol term if alcoholic drinks ever show up.
    val kcalPer100g = if (proteins == null && carbs == null && fats == null) null
    else (4 * (proteins ?: 0.0) + 4 * (carbs ?: 0.0) + 9 * (fats ?: 0.0)).roundToInt()

    return MenuItem().apply {
        this.restaurant = restaurant
        name = item.name
        servingGrams = grams
        kcal = kcalPer100g
        this.proteins = proteins
        this.fats = fats
        this.saturatedFats = per100(item.saturatedFats)
        this.carboHydrates = carbs
        this.sugar = per100(item.sugar)
        this.fibre = per100(item.fibre)
        this.salt = per100(item.salt)
    }
}
