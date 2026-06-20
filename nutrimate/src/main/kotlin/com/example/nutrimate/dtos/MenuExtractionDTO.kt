package com.example.nutrimate.dtos

import com.example.nutrimate.model.MenuItem
import com.example.nutrimate.model.Restaurant

data class MenuExtractionDTO (
    val menuItems: List<MenuItem>,
    val restaurant: Restaurant?
)