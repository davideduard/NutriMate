package com.example.nutrimate.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.Transient
import kotlin.math.roundToInt

@Entity
@Table(name = "menu_items")
class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    var restaurant: Restaurant? = null

    var name: String? = null
    var servingGrams: Int? = null

    // All nutrient fields below are PER 100g (kept as printed). kcal is computed from the macros,
    // not read off the menu, so a misread energy cell can't decouple it from the macros.
    var kcal: Int? = null
    var proteins: Double? = null
    var fats: Double? = null
    var saturatedFats: Double? = null
    var carboHydrates: Double? = null
    var sugar: Double? = null
    var fibre: Double? = null
    var salt: Double? = null

    @get:Transient
    val kcalPerServing: Int?
        get() = if (kcal != null && servingGrams != null) (kcal!! * servingGrams!! / 100.0).roundToInt() else null
}